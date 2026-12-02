export interface CountryOption {
  code: string;
  labelRu: string;
  labelEn: string;
}

export const COUNTRIES: CountryOption[] = [
  { code: 'BY', labelRu: 'Беларусь (BY)', labelEn: 'Belarus (BY)' },
  { code: 'RU', labelRu: 'Россия (RU)', labelEn: 'Russia (RU)' },
  { code: 'KZ', labelRu: 'Казахстан (KZ)', labelEn: 'Kazakhstan (KZ)' },
  { code: 'UA', labelRu: 'Украина (UA)', labelEn: 'Ukraine (UA)' },
  { code: 'UZ', labelRu: 'Узбекистан (UZ)', labelEn: 'Uzbekistan (UZ)' },
  { code: 'AM', labelRu: 'Армения (AM)', labelEn: 'Armenia (AM)' },
  { code: 'AZ', labelRu: 'Азербайджан (AZ)', labelEn: 'Azerbaijan (AZ)' },
  { code: 'GE', labelRu: 'Грузия (GE)', labelEn: 'Georgia (GE)' },
  { code: 'KG', labelRu: 'Кыргызстан (KG)', labelEn: 'Kyrgyzstan (KG)' },
  { code: 'MD', labelRu: 'Молдова (MD)', labelEn: 'Moldova (MD)' },
  { code: 'TJ', labelRu: 'Таджикистан (TJ)', labelEn: 'Tajikistan (TJ)' },
  { code: 'TM', labelRu: 'Туркменистан (TM)', labelEn: 'Turkmenistan (TM)' },
  { code: 'DE', labelRu: 'Германия (DE)', labelEn: 'Germany (DE)' },
  { code: 'PL', labelRu: 'Польша (PL)', labelEn: 'Poland (PL)' },
  { code: 'LT', labelRu: 'Литва (LT)', labelEn: 'Lithuania (LT)' },
  { code: 'LV', labelRu: 'Латвия (LV)', labelEn: 'Latvia (LV)' },
  { code: 'EE', labelRu: 'Эстония (EE)', labelEn: 'Estonia (EE)' },
  { code: 'GB', labelRu: 'Великобритания (GB)', labelEn: 'United Kingdom (GB)' },
  { code: 'US', labelRu: 'США (US)', labelEn: 'United States (US)' },
];

const NAME_TO_ISO: Record<string, string> = {
  беларусь: 'BY',
  'республика беларусь': 'BY',
  белоруссия: 'BY',
  рб: 'BY',
  belarus: 'BY',
  россия: 'RU',
  'российская федерация': 'RU',
  рф: 'RU',
  russia: 'RU',
  'russian federation': 'RU',
  казахстан: 'KZ',
  'республика казахстан': 'KZ',
  рк: 'KZ',
  kazakhstan: 'KZ',
  украина: 'UA',
  ukraine: 'UA',
  узбекистан: 'UZ',
  uzbekistan: 'UZ',
  армения: 'AM',
  armenia: 'AM',
  азербайджан: 'AZ',
  azerbaijan: 'AZ',
  грузия: 'GE',
  georgia: 'GE',
  кыргызстан: 'KG',
  киргизия: 'KG',
  kyrgyzstan: 'KG',
  молдова: 'MD',
  moldova: 'MD',
  таджикистан: 'TJ',
  tajikistan: 'TJ',
  туркменистан: 'TM',
  turkmenistan: 'TM',
  германия: 'DE',
  germany: 'DE',
  польша: 'PL',
  poland: 'PL',
  литва: 'LT',
  lithuania: 'LT',
  латвия: 'LV',
  latvia: 'LV',
  эстония: 'EE',
  estonia: 'EE',
  великобритания: 'GB',
  англия: 'GB',
  'united kingdom': 'GB',
  uk: 'GB',
  сша: 'US',
  'соединенные штаты': 'US',
  'united states': 'US',
  usa: 'US',
};

/**
 * Normalizes a stored country name or code (e.g. "Беларусь" -> "BY") to an ISO-2/3 code.
 */
export function normalizeCountryCode(raw?: string): string {
  if (!raw) return '';
  const trimmed = raw.trim();
  if (!trimmed) return '';
  if (/^[A-Za-z]{2,3}$/.test(trimmed)) {
    return trimmed.toUpperCase();
  }
  return NAME_TO_ISO[trimmed.toLowerCase()] || trimmed;
}
