# Gardă – aplicația mobilă pentru angajați

Aplicație Expo (React Native) care folosește același server Spring Boot ca aplicația web.

## Ce poate face angajatul
- **Ture**: își vede turele publicate, filtrate pe lună, cu numărul de ture, ore și nopți.
- **Secția**: alege o zi și vede cine e de gardă ziua și noaptea în secția lui.
- **Cereri**: trimite cereri de disponibilitate (cu completare automată prin AI) și de concediu și le vede statusul.
- **Notificări**: primește live, prin WebSocket, aprobările, publicarea programului și schimbările de tură.

## Pornire
1. Pornește serverul Spring Boot (portul 8083).
2. În acest folder: `npm install`, apoi `npx expo start`.
3. Scanează codul QR cu aplicația Expo Go (telefonul trebuie să fie pe același Wi-Fi cu laptopul).

Adresa serverului se ia automat: este IP-ul laptopului de pe care rulează `npx expo start`.
