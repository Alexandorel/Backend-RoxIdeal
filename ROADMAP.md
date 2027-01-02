# RoxIdeal — ce mai e de implementat

Listă de lucru pentru backend (`Backend-RoxIdeal`) și web (`RoxIdeal 2`).
Bifează `[x]` când un punct e gata. Etichete: **[backend]**, **[web]**, **[android]**, **[decizie]** (trebuie hotărât înainte de cod).

Ultima actualizare: 2027-01-02 (branduri, poze de produs, comenzi în admin, plata ramburs, date de contact).

---

## ✅ Gata

- [x] Catalog: listă, căutare, filtre, detalii produs, CRUD admin
- [x] Autentificare sigură: cookie HttpOnly + CSRF (web), token Bearer (Android), `/me`, logout, limită la login, validare `iss`
- [x] Login + register pe web (design nou)
- [x] Coș: backend + web (buton pe produs și pe card, pagină `/cos`, mini-coș în dreapta)
- [x] Cookie fără `Secure` doar pe profilul `dev` (Safari pe localhost)

---

## 0. Imediat

- [x] PR `dev` → `main` cu coșul (PR #13)
- [ ] PR `dev` → `main`: fix-ul Safari (`2b751b6`), panoul de admin, branduri, poze, comenzi în admin

---

## 1. Comenzi (Faza 5) — 🔴 esențial

- [x] **[decizie]** Comandă fără cont? → **Acum doar cu cont (A)**; comanda fără cont (B) mai târziu, vezi secțiunea 7
- [x] **[backend]** Pachet `order`: `Order`, `OrderItem` (prețul copiat în comandă la plasare), `OrderStatus`
- [x] **[backend]** Migrare Flyway pentru `orders` + `order_items`
- [x] **[backend]** `placeFromCart` într-o tranzacție: scade stocul, golește coșul, anulează tot la stoc insuficient
- [x] **[backend]** Endpoint-uri: plasare comandă, „comenzile mele”, detalii comandă
- [x] **[backend]** Teste service (`OrderServiceTest`)
- [x] **[backend]** Teste securitate pe endpoint-uri + demo rollback cu curl
- [x] **[web]** Pagina de finalizare: date de livrare, buton „Finalizează comanda” în `/cos`
- [x] **[web]** Pagina „Comenzile mele” + confirmarea comenzii

## 2. Livrare și plată — 🔴 esențial

- [ ] **[decizie]** Pragul de livrare gratuită (topbar-ul are încă `[PRAG]`), costul livrării, termenul estimat
- [ ] **[backend]** Cost livrare calculat pe server, inclus în totalul comenzii
- [x] **[backend] [web]** Plata ramburs: `PaymentMethod` pe comandă (V11, comenzile vechi = ramburs), secțiunea „Plată” la checkout, metoda în „Comenzile mele” și „De încasat la livrare” în admin, cu teste (2027-01-02)
- [ ] **[decizie]** Taxa de ramburs (de discutat cu clientul); dacă există: adăugată în totalul comenzii, pe server
- [ ] **[decizie]** La curier se plătește doar numerar sau și cu cardul? (depinde de firma de curierat; abia apoi se scrie pe site)
- [ ] **[backend] [web]** Date de facturare pe firmă (CUI, denumire, adresă), opțional la comandă
- [ ] **[decizie]** Ridicare din showroom/depozit? (Hornbach oferă ridicare din magazin)

## 3. Calculator de necesar — 🟠 poziționarea site-ului

> Site-ul îl promite deja în 3 locuri (filtre, „Calculezi necesarul” pe prima pagină, secțiunea San Marco), dar nu există.

- [x] **[decizie]** 2026-12-29: **amânat** — de discutat cu clientul. Plan pregătit: întâi riflaje (doar web, `coverage` există), vopsele/tencuieli după datele de consum din fișele San Marco
- [x] **[web]** Până atunci: scoate sau reformulează cele 3 promisiuni de pe site (2026-12-29: reformulate; scoase și promisiunile card/ramburs/OP)

- [x] **[android]** Verifică dacă `RoxIdeal---Calcul-Mobil` are deja logica de calcul → nu are
- [ ] **[web]** Calculator pe pagina produsului: m² perete → bucăți/pachete, cu rezervă pentru tăieturi (ex. +10%)
- [ ] **[web]** Buton „Adaugă în coș cantitatea calculată”
- [ ] **[backend] [web]** Vânzare pe pachet/m²: afișare „1 cutie = X m²” (câmpul `coverage` există deja)
- [ ] **[web]** Consum de vopsea/tencuială San Marco după suprafață

## 4. Pagini legale și link-uri moarte — 🔴 obligatoriu legal în România

- [ ] **[web]** Termeni și condiții
- [ ] **[web]** Politica de retur (drept de retragere 14 zile)
- [ ] **[web]** Politica de confidențialitate (GDPR)
- [ ] **[web]** Banner de cookie-uri
- [ ] **[web]** Link-uri ANPC (SAL) și SOL
- [ ] **[web]** Pagina „Livrare și retur”
- [x] **[web]** Datele de contact într-un singur loc (`src/contact.js`: telefon, email, adresă, program); footerul le folosește, cu link `tel:` și `mailto:` (2027-01-02)
- [ ] **[web]** Footer: CUI și nr. Registrul Comerțului (acum `[CUI]`, `[NR. REG. COM.]`) → `COMPANY` în `src/contact.js`
- [ ] **[web]** Pagina „Contact” (acum `#contact`), cu datele din `src/contact.js`
- [ ] **[web]** Formularul de newsletter: funcțional sau scos (acum doar reîncarcă pagina)

## 5. Poze reale — 🔴 esențial

- [x] **[decizie]** Unde se țin pozele → **pe disc**, în folderul `uploads/` (`UPLOADS_DIR`), servite la `/uploads/...`
- [x] **[backend]** Upload o poză per produs, doar admin (JPG/PNG/WEBP verificate după conținut, max 5 MB) + teste (2026-12-30)
- [x] **[web]** Poza în formularul de admin (și la produs nou), pe card și pe pagina produsului (2026-12-30)
- [ ] **[backend] [web]** Galerie: mai multe poze per produs
- [ ] **[web]** Poza și în coș (pagina `/cos` și mini-coșul); serverul trimite deja `imageUrl`
- [ ] Deploy: folderul `uploads/` păstrat între reporniri (volum / disc persistent)

## 6. Alegere rapidă a materialelor — 🟠

- [ ] **[backend] [web]** Comandă de mostre (riflaje, tencuieli decorative)
- [ ] **[backend] [web]** „Îți mai trebuie”: produse recomandate împreună (adeziv, profile, clipsuri, grund)
- [ ] **[backend] [web]** Fișe tehnice și ghiduri de montaj în PDF, legate de produs (San Marco are fișe în română)
- [ ] **[backend] [web]** Filtre de nișă: material (lemn, MDF, PVC, acustic), cameră (baie/umed), dimensiuni, interval de preț
- [ ] **[decizie]** Ce înseamnă „La comandă” (stoc 0): butonul rămâne activ cu eroare, sau dezactivat cu „Stoc epuizat”?

## 7. Încredere și conversie — 🟡

- [ ] **[web]** Galeria „Proiecte realizate” (Roxid Montaje); acum link mort
- [x] **[web]** „Cere consultanță” → WhatsApp cu mesaj pregătit (`src/contact.js`)
- [ ] **[backend] [web]** Formular de ofertă de montaj (salvat pe server), dacă WhatsApp nu ajunge
- [ ] **[backend] [web]** Recenzii la produse (doar de la cumpărători reali)
- [ ] **[backend] [web]** Resetare parolă („Am uitat parola”), cu email
- [x] **[backend] [web]** „Contul meu” (`/cont`) + „Setări siguranță” (`/cont/siguranta`): schimbare email, parolă, telefon
- [ ] **[backend]** Email de confirmare la schimbarea emailului (după ce există trimitere de emailuri)
- [ ] **[backend] [web]** Cont client: adrese salvate, date de facturare salvate
- [ ] **[backend] [web]** Comandă fără cont (varianta B): coș de vizitator în browser, `orders.user_id` devine opțional + email de contact

## 8. Restanțe Lab 2 (facultate, prin REST)

- [ ] **[backend]** `@Transactional(readOnly = true)` pe clasa de service
- [ ] **[backend]** `createdAt` + `@PrePersist` (migrare nouă)
- [ ] **[backend]** `@OneToMany(mappedBy)` în `Category`
- [ ] **[backend]** `@Query` + proiecție: categorii cu numărul de produse
- [x] **[backend]** `@Size` / `@Digits` + mesaje în română în `ProductRequest` (+ `ProductRequestTest`)
- [ ] **[backend]** Experimente 8.1 (LazyInitializationException) și 8.2 (validate la câmp redenumit)
- [ ] Branch `feature/lab2-catalog` + PR

## 9. Teste și curățenie

- [ ] **[backend]** `CategoryServiceTest` (duplicat la create/update, delete cu produse)
- [ ] **[backend]** `ProductServiceTest`
- [ ] **[backend]** Test: CUSTOMER → 403 la ștergere produs
- [ ] **[backend]** Handler `HttpMessageNotReadableException` → 400 curat (acum stack trace la enum invalid)
- [ ] **[backend]** Date reale în catalog în locul celor placeholder (`[PREȚ]`, `[NR]`)
- [ ] **[web]** Componenta `Field` într-un fișier comun (copiată în `Register`, `Checkout`, `Security`)
- [ ] **[backend]** Formatul telefonului într-o constantă comună (`RegisterRequest`, `PlaceOrderRequest`, `ChangePhoneRequest`)
- [ ] **[backend]** Opțional: `NOT NULL` pe `unit` / `category_id` + index pe `products.category_id`
- [ ] **[web]** Demo CSRF: pagină „atacator” (pasul E din planul de securitate)

## 10. Mai târziu — 🟢

- [ ] **[web]** SEO: URL-uri cu nume (`/produs/riflaj-stejar-alb`), titlu/descriere per pagină, sitemap
- [x] **[web]** Panou de administrare `/admin`: layout propriu, dashboard stoc, produse (listă, adăugare, modificare, ștergere) (2026-12-29)
- [x] **[backend] [web]** Admin: comenzi (listă cu filtru, detalii, schimbare stare, anulare cu stoc pus la loc o singură dată) + card „comenzi noi” în dashboard, cu teste (2027-01-02)
- [ ] **[web]** Admin: unitatea (m², buc.) la cantitate în detaliile comenzii
- [ ] **[backend]** Admin: paginare la lista de comenzi (când sunt sute)
- [ ] **[backend] [web]** Admin: ascundere produs în loc de ștergere (V12, coloana `active`)
- [x] **[backend] [web]** Admin: categorii (`/admin/categorii`, mesaje în română în `CategoryRequest`)
- [x] **[backend] [web]** Branduri ca tabel separat (V9, V10): `/admin/branduri`, listă de alegere în formularul de produs, filtru după slug (`?brand=san-marco`) (2026-12-30)
- [x] **[backend] [web]** Categorii după tip, brandul = producătorul (V8); filtru de brand în catalog (2026-12-29)
- [ ] **[client]** Producătorii reali pentru riflaje și accesorii (9 produse fără brand; se completează din admin)
- [ ] **[backend]** Plata cu cardul (Faza 6)
- [ ] **[backend] [web]** Coduri de reducere / promoții
- [ ] **[web]** Comparare produse

## 11. Deploy / producție

- [ ] **[backend]** Chei RSA fixe din variabile de mediu (acum login-ul se pierde la fiecare repornire)
- [ ] HTTPS (obligatoriu: cookie-ul e `Secure` în afara profilului `dev`)
- [ ] Profilul `dev` NU se activează în producție (ar porni `UserSeeder` cu parola `Parola123`)
- [ ] CSP, devtools oprite, reverse proxy same-origin
- [ ] **[backend]** Revocare JWT (denylist sau refresh token), amânată
