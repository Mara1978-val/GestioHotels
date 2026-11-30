# GestioHotels 🏨

Aplicació de gestió de reserves d'hotel creada en Java com a exercici de programació. Inclou la versió original de consola i una **versió web interactiva** publicada amb GitHub Pages.

## 🌐 Provar-ho via web

**[https://mara1978-val.github.io/GestioHotels/](https://mara1978-val.github.io/GestioHotels/)**

La versió web replica exactament la mateixa lògica del programa Java (preus, IVA, disponibilitat i generació de codis de reserva), però amb interfície gràfica: reserves, alliberaments, consultes per codi i llistat de reserves per tipus.

## 📁 Estructura del projecte

```
GestioHotels/
├── index.html                              # Interfície web (GitHub Pages)
├── styles.css                              # Estils de la interfície
├── app.js                                  # Lògica web (port del Java)
├── README.md
└── gestiohotels_exerciciavaluable/
    └── GestioReservesHotel.java            # Codi Java original
```

## ▶️ Executar la versió Java (consola)

Requisits: JDK 8 o superior.

```bash
javac -encoding UTF-8 gestiohotels_exerciciavaluable/GestioReservesHotel.java
java gestiohotels_exerciciavaluable.GestioReservesHotel
```

## 📋 Funcionalitats

| Opció | Descripció |
|-------|------------|
| 1 | Reservar una habitació (tipus + serveis addicionals) |
| 2 | Alliberar una habitació amb el codi de reserva |
| 3 | Consultar disponibilitat per tipus d'habitació |
| 4 | Consultar les dades d'una reserva pel seu codi |
| 5 | Consultar reserves per tipus d'habitació |
| 6 | Sortir |

## 🏷️ Dades del sistema

- **Habitacions:** Estàndard (30 unitats, 50 €/nit) · Suite (20 unitats, 100 €/nit) · Deluxe (10 unitats, 150 €/nit)
- **Serveis addicionals:** Esmorzar (10 €) · Gimnàs (15 €) · Spa (20 €) · Piscina (25 €)
- **IVA:** 21 % sobre el total de la reserva
- **Codi de reserva:** únic, de tres xifres (100–999)

## 🛠️ Tecnologies

- **Java** — versió original de consola (`Scanner`, `HashMap`, `ArrayList`)
- **HTML / CSS / JavaScript** — versió web sense dependències externes
- **GitHub Pages** — allotjament de la versió web
