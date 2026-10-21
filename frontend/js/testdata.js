// Zentrale Testdaten. Generische Bezeichnungen ("Testkunde 1" usw.), keine
// erfundenen Firmennamen — bewusst so gehalten, damit später der Umstieg auf
// echte Daten aus der REST-API (Punkt 5) nicht mit Demo-Branding verwechselt
// werden kann. Beträge sind in EUR hinterlegt; die Anzeige rechnet über
// js/currency.js in die gewählte Währung um.
window.ERP_TESTDATA = {

  customers: [
    { id: "K-001", name: "Testkunde 1", ort: "Frankfurt am Main", branche: "Großhandel",
      website: "www.testkunde-1.example", adresse: "Musterstraße 12, 60313 Frankfurt am Main",
      ansprechpartner: "A. Müller", telefon: "+49 69 1234560", email: "kontakt@testkunde-1.example",
      kundeSeit: "2024-02-11", umsatzEur: 58420, status: "aktiv",
      notizen: "Rahmenvertrag läuft bis Ende 2026." },
    { id: "K-002", name: "Testkunde 2", ort: "Leipzig", branche: "Maschinenbau",
      website: "www.testkunde-2.example", adresse: "Beispielweg 4, 04109 Leipzig",
      ansprechpartner: "S. Keller", telefon: "+49 341 1234561", email: "kontakt@testkunde-2.example",
      kundeSeit: "2023-09-02", umsatzEur: 31200, status: "aktiv",
      notizen: "" },
    { id: "K-003", name: "Testkunde 3", ort: "Köln", branche: "Einzelhandel",
      website: "www.testkunde-3.example", adresse: "Probeallee 7, 50667 Köln",
      ansprechpartner: "J. Fischer", telefon: "+49 221 1234562", email: "kontakt@testkunde-3.example",
      kundeSeit: "2025-01-20", umsatzEur: 14980, status: "aktiv",
      notizen: "Bevorzugt Lieferung donnerstags." },
    { id: "K-004", name: "Testkunde 4", ort: "Hamburg", branche: "Logistik",
      website: "www.testkunde-4.example", adresse: "Hafenweg 9, 20457 Hamburg",
      ansprechpartner: "N. Schulz", telefon: "+49 40 1234563", email: "kontakt@testkunde-4.example",
      kundeSeit: "2022-06-15", umsatzEur: 92750, status: "aktiv",
      notizen: "" },
    { id: "K-005", name: "Testkunde 5", ort: "Stuttgart", branche: "Automotive",
      website: "www.testkunde-5.example", adresse: "Werkstraße 2, 70173 Stuttgart",
      ansprechpartner: "L. Hartmann", telefon: "+49 711 1234564", email: "kontakt@testkunde-5.example",
      kundeSeit: "2024-11-30", umsatzEur: 9400, status: "inaktiv",
      notizen: "Letzte Bestellung vor 7 Monaten." }
  ],

  products: [
    { sku: "P-1001", name: "Testprodukt 1", bestand: 420, mindestbestand: 100, preisEur: 24.90 },
    { sku: "P-1002", name: "Testprodukt 2", bestand: 58,  mindestbestand: 75,  preisEur: 149.00 },
    { sku: "P-1003", name: "Testprodukt 3", bestand: 1250, mindestbestand: 200, preisEur: 3.50 },
    { sku: "P-1004", name: "Testprodukt 4", bestand: 12,  mindestbestand: 50,  preisEur: 899.00 },
    { sku: "P-1005", name: "Testprodukt 5", bestand: 310, mindestbestand: 80,  preisEur: 59.90 }
  ],

  projects: [
    { id: "PR-001", name: "Interne Systemmigration", typ: "intern", kundeId: null,
      team: ["Testuser 1", "Testuser 4"], status: "laufend" },
    { id: "PR-002", name: "Webshop-Relaunch", typ: "extern", kundeId: "K-002",
      team: ["Testuser 2", "Testuser 3"], status: "laufend" },
    { id: "PR-003", name: "Lagerprozess-Optimierung", typ: "intern", kundeId: null,
      team: ["Testuser 4"], status: "geplant" },
    { id: "PR-004", name: "ERP-Anbindung Testkunde 4", typ: "extern", kundeId: "K-004",
      team: ["Testuser 1", "Testuser 2", "Testuser 3"], status: "abgeschlossen" },
    { id: "PR-005", name: "Rollout CRM-Schulung", typ: "extern", kundeId: "K-001",
      team: ["Testuser 2"], status: "geplant" },
    { id: "PR-006", name: "Interne Prozessdokumentation", typ: "intern", kundeId: null,
      team: ["Testuser 3", "Testuser 4"], status: "abgeschlossen" }
  ],

  orders: [
    { nummer: "AU-2026-0287", kundeId: "K-001", datum: "2026-10-20", betragEur: 3620, status: "abgeschlossen" },
    { nummer: "AU-2026-0288", kundeId: "K-003", datum: "2026-10-19", betragEur: 1180, status: "offen" },
    { nummer: "AU-2026-0289", kundeId: "K-004", datum: "2026-10-18", betragEur: 7430, status: "versand" },
    { nummer: "AU-2026-0290", kundeId: "K-002", datum: "2026-10-17", betragEur: 2250, status: "offen" },
    { nummer: "AU-2026-0291", kundeId: "K-001", datum: "2026-10-14", betragEur: 980, status: "abgeschlossen" }
  ],

  invoices: [
    { nummer: "RE-2026-0113", kundeId: "K-003", faelligAm: "2026-11-03", betragEur: 1840, status: "offen" },
    { nummer: "RE-2026-0112", kundeId: "K-004", faelligAm: "2026-10-25", betragEur: 7430, status: "offen" },
    { nummer: "RE-2026-0109", kundeId: "K-005", faelligAm: "2026-09-30", betragEur: 940, status: "ueberfaellig" },
    { nummer: "RE-2026-0105", kundeId: "K-001", faelligAm: "2026-09-15", betragEur: 3620, status: "bezahlt" },
    { nummer: "RE-2026-0101", kundeId: "K-002", faelligAm: "2026-08-28", betragEur: 2250, status: "bezahlt" }
  ],

  users: [
    { name: "Testuser 1", email: "testuser1@testfirma.de", rolle: "Administrator", status: "aktiv" },
    { name: "Testuser 2", email: "testuser2@testfirma.de", rolle: "Vertrieb", status: "aktiv" },
    { name: "Testuser 3", email: "testuser3@testfirma.de", rolle: "Buchhaltung", status: "aktiv" },
    { name: "Testuser 4", email: "testuser4@testfirma.de", rolle: "Lager", status: "inaktiv" }
  ],

    // Für die Dashboard-Diagramme: Umsatz der letzten 6 Monate.
  revenueHistory: [
    { monat: "Mai",  betragEur: 31200 },
    { monat: "Jun",  betragEur: 38750 },
    { monat: "Jul",  betragEur: 35420 },
    { monat: "Aug",  betragEur: 29980 },
    { monat: "Sep",  betragEur: 41600 },
    { monat: "Okt",  betragEur: 48250 }
  ]
};
