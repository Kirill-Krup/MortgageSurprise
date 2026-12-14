package com.surprise.mortgagesurprise.qa.util

import com.fasterxml.jackson.databind.ObjectMapper
import com.mongodb.client.MongoClients
import org.bson.Document
import org.testcontainers.containers.ComposeContainer
import redis.clients.jedis.Jedis
import java.net.URI
import java.net.URLEncoder
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.charset.StandardCharsets
import java.sql.DriverManager
import java.util.Base64

object StateCleanerUtil {

    private val objectMapper = ObjectMapper()

    fun clean(httpClient: HttpClient, environment: ComposeContainer) {
        cleanPostgres(environment)
        cleanMongo(environment)
        cleanRedis(environment)
        cleanRabbitMq(environment, httpClient)
        cleanMailpit(environment, httpClient)
    }

    private fun cleanPostgres(environment: ComposeContainer) {
        val host = environment.getServiceHost("postgres", 5432)
        val port = environment.getServicePort("postgres", 5432)
        val db = envOrDefault("POSTGRES_DB", "mortgagesurprise")
        val user = envOrDefault("POSTGRES_USER", "postgres")
        val password = envOrDefault("POSTGRES_PASSWORD", "postgres")
        val url = "jdbc:postgresql://$host:$port/$db"

        DriverManager.getConnection(url, user, password).use { conn ->
            conn.createStatement().use { stmt ->
                val tables = mutableListOf<String>()
                stmt.executeQuery(
                    "SELECT tablename FROM pg_tables WHERE schemaname = 'public' " +
                        "AND tablename NOT IN (" +
                        "'flyway_schema_history', 'databasechangelog', 'databasechangeloglock', " +
                        "'users', 'bank_offers', 'microloan_configs', 'microloan_rates', " +
                        "'exchange_rates', 'ab_test_variants'" +
                        ")"
                ).use { rs ->
                    while (rs.next()) {
                        tables.add("\"" + rs.getString("tablename").replace("\"", "\"\"") + "\"")
                    }
                }

                if (tables.isNotEmpty()) {
                    stmt.execute("TRUNCATE TABLE ${tables.joinToString(", ")} RESTART IDENTITY CASCADE")
                }
            }
        }
    }

    private fun cleanMongo(environment: ComposeContainer) {
        val host = environment.getServiceHost("mongodb", 27017)
        val port = environment.getServicePort("mongodb", 27017)
        val dbName = envOrDefault("MONGO_DB", "mortgagesurprise")
        val uri = "mongodb://$host:$port"

        MongoClients.create(uri).use { client ->
            val db = client.getDatabase(dbName)
            for (collectionName in db.listCollectionNames()) {
                db.getCollection(collectionName).deleteMany(Document())
            }
        }
    }

    private fun cleanRedis(environment: ComposeContainer) {
        val host = environment.getServiceHost("redis", 6379)
        val port = environment.getServicePort("redis", 6379)
        val password = System.getenv("REDIS_PASSWORD")

        Jedis(host, port).use { jedis ->
            if (!password.isNullOrBlank()) {
                jedis.auth(password)
            }
            jedis.flushAll()
        }
    }

    private fun cleanRabbitMq(environment: ComposeContainer, httpClient: HttpClient) {
        val host = environment.getServiceHost("rabbitmq", 15672)
        val port = environment.getServicePort("rabbitmq", 15672)
        val user = envOrDefault("RABBITMQ_USER", "guest")
        val password = envOrDefault("RABBITMQ_PASSWORD", "guest")
        val auth = Base64.getEncoder()
            .encodeToString("$user:$password".toByteArray(StandardCharsets.UTF_8))

        val baseUrl = "http://$host:$port"
        val listRequest = HttpRequest.newBuilder()
            .uri(URI.create("$baseUrl/api/queues"))
            .header("Authorization", "Basic $auth")
            .GET()
            .build()

        val response = httpClient.send(listRequest, HttpResponse.BodyHandlers.ofString())
        check(response.statusCode() == 200) {
            "Failed to list RabbitMQ queues: HTTP ${response.statusCode()}"
        }

        for ((vhost, name) in extractVhostAndQueueNames(response.body())) {
            val encodedVhost = urlEncodePathSegment(vhost)
            val encodedQueue = urlEncodePathSegment(name)
            val purgeRequest = HttpRequest.newBuilder()
                .uri(URI.create("$baseUrl/api/queues/$encodedVhost/$encodedQueue/contents"))
                .header("Authorization", "Basic $auth")
                .method("DELETE", HttpRequest.BodyPublishers.noBody())
                .build()
            val purgeResponse = httpClient.send(purgeRequest, HttpResponse.BodyHandlers.ofString())
            check(purgeResponse.statusCode() in 200..299) {
                "Failed to purge RabbitMQ queue '$name' in vhost '$vhost': HTTP ${purgeResponse.statusCode()}"
            }
        }
    }

    private fun cleanMailpit(environment: ComposeContainer, httpClient: HttpClient) {
        val host = environment.getServiceHost("mailpit", 8025)
        val port = environment.getServicePort("mailpit", 8025)
        val url = "http://$host:$port/api/v1/messages"

        val request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .method("DELETE", HttpRequest.BodyPublishers.ofString("{\"ids\":[]}"))
            .header("Content-Type", "application/json")
            .build()

        val response = httpClient.send(request, HttpResponse.BodyHandlers.ofString())
        check(response.statusCode() in 200..299) {
            "Failed to clean Mailpit messages: HTTP ${response.statusCode()}"
        }
    }

    private fun extractVhostAndQueueNames(json: String): List<Pair<String, String>> {
        val root = objectMapper.readTree(json)
        if (!root.isArray) return emptyList()

        return root.mapNotNull { node ->
            val vhost = node.path("vhost").asText("").takeIf { it.isNotBlank() }
            val name = node.path("name").asText("").takeIf { it.isNotBlank() }
            if (vhost != null && name != null) vhost to name else null
        }
    }

    private fun urlEncodePathSegment(value: String): String =
        URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20")

    private fun envOrDefault(key: String, fallback: String): String =
        System.getenv(key)?.takeIf { it.isNotBlank() } ?: fallback
}
