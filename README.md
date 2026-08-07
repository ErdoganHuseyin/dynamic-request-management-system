# 🏢 Dinamik Talep ve Onay Yönetim Sistemi

> **Şirket içi izin, masraf ve ekipman taleplerini tek bir akıştan yöneten; kurallara göre dinamik olarak onay zinciri üreten, Spring Boot tabanlı bir backend sistemi.**

[![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.0-brightgreen?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Maven](https://img.shields.io/badge/Build-Maven-C71A36?logo=apachemaven&logoColor=white)](https://maven.apache.org/)
[![MySQL](https://img.shields.io/badge/DB-MySQL-4479A1?logo=mysql&logoColor=white)](https://www.mysql.com/)
[![H2](https://img.shields.io/badge/Test-H2-1F4F9C)](https://www.h2database.com/)
[![Flyway](https://img.shields.io/badge/Migrations-Flyway-CC0200?logo=flyway&logoColor=white)](https://flywaydb.org/)
[![Lombok](https://img.shields.io/badge/Code-Lombok-CA4245)](https://projectlombok.org/)


---

## Hızlı Kurulum ve Deneme

```bash
# 1. Repoyu klonla
git clone https://github.com/ErdoganHuseyin/dynamic-request-management-system.git
cd dynamic-request-management-system/dynamic-request-system

# 2. MySQL'de veritabanını oluştur
mysql -u root -p -e "CREATE DATABASE request_management_db CHARACTER SET utf8mb4;"

# 3. Çalıştır (Flyway V1→V12 otomatik migrate eder + demo verisi yükler)
./mvnw spring-boot:run
```

Uygulama `http://localhost:8080` üzerinde ayağa kalkar. V12 migration ile 5 demo kullanıcı + 6 rol otomatik yüklenir, ayrıca seed SQL çalıştırmana gerek kalmaz.

### 🧪 Hızlı doğrulama

```bash
# Ali (id=1) 2 günlük izin açsın
curl -X POST http://localhost:8080/api/leave-requests \
  -H "X-User-Id: 1" -H "Content-Type: application/json" \
  -d '{"leaveType":"ANNUAL_LEAVE","startDate":"2026-08-10","endDate":"2026-08-11","description":"test"}'

# Submit
curl -X POST http://localhost:8080/api/leave-requests/1/submit -H "X-User-Id: 1"

# Müge (id=2) onaylasın
curl -X POST http://localhost:8080/api/approval-steps/1/approve \
  -H "X-User-Id: 2" -H "Content-Type: application/json" \
  -d '{"comment":"onay"}'
```

Sonuç: `status: "APPROVED"` 🎉

### 📬 Postman ile test

`docs/postman/DynamicRequestSystem.postman_collection.json` dosyasını Postman'e import et — 6 klasörde 20+ hazır request var. Environment'te `baseUrl` ve `currentUserId` değişkenlerini ayarlaman yeterli.

### 👥 Demo kullanıcı haritası

| ID  | İsim  | Roller                  | Ne yapar |
| --- | ----- | ----------------------- | -------- |
| 1   | Ali   | EMPLOYEE                | Talep açar |
| 2   | Müge  | EMPLOYEE, MANAGER       | Departman yöneticisi, ilk onay |
| 3   | Hasan | HR_SPECIALIST           | İzin > 3 gün, eğitim masrafı |
| 4   | Figen | FINANCE_APPROVER        | Masraf finans onayı |
| 5   | İlker | IT_ADMIN                | Yüksek maliyetli ekipman |

User değiştirmek için `X-User-Id` header'ını değiştir.


---

## 📑 İçindekiler

- [🎯 Proje Hakkında](#-proje-hakkında)
- [✨ Özellikler](#-özellikler)
- [🧱 Teknoloji Stack](#-teknoloji-stack)
- [🏗️ Mimari Genel Bakış](#️-mimari-genel-bakış)
- [👥 Roller](#-roller)
- [📝 Talep Tipleri ve İş Kuralları](#-talep-tipleri-ve-iş-kuralları)
- [🔄 Statü Mimarisi](#-statü-mimarisi)
- [🚀 Kurulum (Detaylı)](#-kurulum-detaylı)
- [⚙️ Konfigürasyon](#️-konfigürasyon)
- [🗃️ Veritabanı ve Migration'lar](#️-veritabanı-ve-migrationlar)
- [🧪 Testler](#-testler)
- [📡 API Endpoint'leri](#-api-endpointleri)
- [🛠 Manuel Test (Postman)](#-manuel-test-postman)
- [📂 Proje Yapısı](#-proje-yapısı)
- [💡 Projeden Notlar](#-projeden-notlar)
- [🚧 Bilinen Sınırlamalar (v1.0)](#-bilinen-sınırlamalar-v10)
- [🤝 Katkıda Bulunma](#-katkıda-bulunma)
- [📄 Lisans](#-lisans)

---

## 🎯 Proje Hakkında

**Dinamik Talep ve Onay Yönetim Sistemi**, şirket çalışanlarının *izin*, *masraf* ve *ekipman* gibi farklı türdeki talepleri tek bir backend üzerinden oluşturabilmesini, **her talep tipinin kendi onay kurallarına ve onay zincirine sahip olmasını** sağlayan bir Spring Boot uygulamasıdır.

Geleneksel statik iş akışlarının aksine, bu sistemde onay adımları **kod seviyesinde sabit olarak yazılmaz**; talebin tipi, alt tipi, miktarı ve gün sayısı gibi alanlara bakılarak **çalışma zamanında (runtime) üretilir**. Bu sayede:

- ✅ Yeni bir talep tipi eklemek = yeni bir `ApprovalFlowPolicy` implementasyonu (mevcut koda dokunmadan)
- ✅ Yeni bir kural eklemek = ilgili policy sınıfında tek metoda ekleme
- ✅ İş kuralları `if-else` yığınına gömülmez, **Strategy Pattern** ile izole

Sistem; **JOINED inheritance** ile tip güvenli veri modeli, **optimistic locking** ile eşzamanlı onay güvenliği ve **Flyway** ile versiyonlanmış veritabanı şeması sunar.

---

## ✨ Özellikler

### 🎯 Temel Özellikler

| # | Özellik | Açıklama |
| - | ------- | -------- |
| 📋 | 3 talep tipi | Leave, Expense, Equipment — tek bir `Request` üst sınıfından `JOINED` inheritance ile türetilmiş |
| 🔀 | Dinamik onay zinciri | Talebin içeriğine göre 1-2 adımlı akışlar çalışma zamanında üretilir |
| 🧠 | Strategy Pattern | `ApprovalFlowPolicy<T>` mimarisi ile yeni talep tipi OCP uyumlu eklenir |
| 👥 | 6 farklı rol | Employee, Manager, HR Specialist, Finance Approver, IT Admin, Company Admin — bir kullanıcı birden fazla role sahip olabilir (`@ManyToMany`) |
| 🏢 | Çoklu şirket desteği | Onayıcı çözümleme şirket kapsamında, cross-company onay engellenir |
| 🛡️ | Optimistic locking | `@Version` ile — aynı anda iki kişi onaylasa bile sadece biri başarılı olur |
| 🚦 | İki katmanlı statü | Talep statüsü (`RequestStatus`) ve adım statüsü (`ApprovalStepStatus`) ayrı yönetilir |
| 📜 | Flyway migration | V1–V12 arası versiyonlanmış SQL, şema değişikliği izlenebilir |
| ❌ | Red comment zorunluluğu | `@NotBlank` ile validate, boş red edilemez |
| 🔒 | Kendi talebini onaylama engeli | Requester, kendi talebinin adımını işleme alamaz |
| 👤 | Manager çözümleme | `MANAGER` rolü her zaman talep sahibinin departman yöneticisidir |
| 🎯 | Deterministik onayıcı seçimi | Birden fazla aday varsa aynı departmandan, sonra en küçük ID'li seçilir |
| 🌐 | Global Exception Handling | `@RestControllerAdvice` ile standart `ErrorResponseDto` |
| ✅ | Bean Validation | `@Valid` ile request body'si doğrulanır, 400 Bad Request olarak döner |

### 🧪 Test Kapsamı

- **Unit testler** — Policy sınıfları, `ApprovalServiceImpl`, `ApproverResolver`, controller validation
- **Integration testler** — `@SpringBootTest` + H2 ile uçtan uca akış
- **Eşzamanlılık testleri** — `ConcurrentApprovalTest` ile optimistic lock doğrulaması
- **Tarihçe testleri** — `ApprovalHistoryTest` ile onay/red/skipped sırası garantisi

---

## 🧱 Teknoloji Stack

| Kategori | Teknoloji | Sürüm | Açıklama |
| --- | --- | --- | --- |
| Dil | Java | 17 | LTS, `record`, `sealed`, pattern matching |
| Framework | Spring Boot | 4.1.0 | Web, Data JPA, Validation |
| Persistence | Spring Data JPA + Hibernate | (Boot ile) | `JOINED` inheritance, `@Version` optimistic lock |
| Veritabanı (Prod) | MySQL | 8.x | `mysql-connector-j` runtime dependency |
| Veritabanı (Test) | H2 | (Boot ile) | `mem:testdb`, `DB_CLOSE_DELAY=-1` |
| Migration | Flyway | (Boot ile) | V1 → V12 versiyonlu SQL dosyaları |
| Validasyon | Hibernate Validator | (Boot ile) | `@NotBlank`, `@NotNull`, `@Positive` |
| Utility | Lombok | (Boot ile) | `@Getter`, `@Setter`, `@Builder`, `@RequiredArgsConstructor` |
| Logging | SLF4J + Logback | (Boot ile) | `log.warn` / `log.info` / `log.error` |
| Test | JUnit 5 + Mockito | (Boot ile) | `MockitoExtension`, `@SpringBootTest` |
| Build | Maven Wrapper | 3.x | JDK dışında bağımlılık gerekmez |

---

## 🏗️ Mimari Genel Bakış

Sistem 5 ana katmandan oluşur. Bağımlılık yönü **Controller → Service → Policy/Repository** şeklindedir.

```
                       ┌────────────────────────────────────────┐
                       │          REST API Katmanı              │
                       │  LeaveController, ExpenseController,   │
                       │  EquipmentController, ApprovalController│
                       └────────────────┬───────────────────────┘
                                        │
                                        ▼
        ┌───────────────────────────────────────────────────────────┐
        │                     Service Katmanı                       │
        │  RequestSubmissionService, ApprovalService,               │
        │  ApproverResolver, CurrentUserProvider + Filter          │
        │  + XxxRequestServiceImpl (her talep tipi için)            │
        └──────┬────────────────────────────────────┬───────────────┘
               │                                    │
               ▼                                    ▼
   ┌──────────────────────┐            ┌──────────────────────────┐
   │  Policy Katmanı      │            │   Repository Katmanı     │
   │  ApprovalFlowPolicy  │            │  Spring Data JPA         │
   │   ├─ LeavePolicy     │            │   ├─ LeaveRequestRepo    │
   │   ├─ ExpensePolicy   │            │   ├─ ExpenseRequestRepo  │
   │   └─ EquipmentPolicy │            │   ├─ EquipmentRequestRepo│
   │  + ApprovalProperties│            │   ├─ ApprovalStepRepo    │
   │  + Resolver (Strategy│            │   ├─ AppUserRepo         │
   │     Pattern)         │            │   ├─ DepartmentRepo      │
   └──────────────────────┘            │   └─ RoleRepo            │
                                       └────────────┬─────────────┘
                                                    │
                                                    ▼
                                       ┌──────────────────────────┐
                                       │   Entity / Domain        │
                                       │  Request (abstract)      │
                                       │   ├─ LeaveRequest        │
                                       │   ├─ ExpenseRequest      │
                                       │   └─ EquipmentRequest    │
                                       │  + ApprovalStep, AppUser,│
                                       │  Department, Company,    │
                                       │  Role                    │
                                       └──────────────────────────┘
```

### Kritik Tasarım Kararları

| Karar | Neden |
| --- | --- |
| **`Request` abstract + JOINED inheritance** | Tüm talep tiplerinin ortak alanlarını (status, requester, approvalSteps, version) tek tabloda toplar, tipe özel alanları ayrı tablolarda tutar |
| **Strategy Pattern — `ApprovalFlowPolicy<T>`** | Yeni talep tipi eklerken mevcut kodu değiştirmeye gerek kalmaz (OCP) |
| **`ApprovalFlowPolicyResolver`** | Spring component injection'ı ile `Map<Class<?>, ApprovalFlowPolicy>` registry'si; runtime'da `request.getClass()` üzerinden doğru policy seçilir |
| **`@Version` Optimistic Lock** | `Request` ve `ApprovalStep` entity'lerinde `@Version Long version`; eşzamanlı iki onaycı aynı adımı onaylarsa JPA `OptimisticLockingFailureException` fırlatır |
| **`@ConfigurationProperties("approval-policy")`** | Eşik değerleri (3 gün, 2000 TL) kod dışından yönetilebilir |
| **`CurrentUserProvider` + `CurrentUserFilter`** | Spring Security gelene kadar `X-User-Id` header'ı ile multi-user test imkânı |
| **Ayrı DTO + Mapper** | Entity doğrudan API'ye dönüşmez; N+1 problemleri kontrol altında |

---

## 👥 Roller

| Rol | Açıklama |
| --- | --- |
| **Employee** | Talep oluşturan normal çalışan |
| **Manager** | Departman yöneticisi, çoğu talebin ilk onaycısı |
| **HR Specialist** | İzin > 3 gün, eğitim masrafları, doğum izni |
| **Finance Approver** | Masraf bütçe kontrolü, yemek eşik üstü |
| **IT Admin** | Yüksek maliyetli ekipman (laptop, monitör) |
| **Company Admin** | Üst yönetim, özel durum son onayı |

> 🔑 **Bir kullanıcının birden fazla rolü olabilir** (örn. bir Manager aynı zamanda Employee'dir). `user_roles` join tablosu ile `@ManyToMany` modellenmiş.

---

## 📝 Talep Tipleri ve İş Kuralları

### 🟢 1. Leave Request (İzin)

| leaveType | Eşik | 1. Onaycı | 2. Onaycı | Akış |
| --- | --- | --- | --- | --- |
| `ANNUAL_LEAVE` | ≤ 3 gün | Manager | — | DRAFT → **Manager** → APPROVED |
| `ANNUAL_LEAVE` | > 3 gün | Manager | HR Specialist | DRAFT → **Manager** → **HR** → APPROVED |
| `CASUAL_LEAVE` | gün sınırı yok | Manager | — | DRAFT → **Manager** → APPROVED |
| `SICK_LEAVE` | gün sınırı yok | HR Specialist | — | DRAFT → **HR** (Manager atlanır) → APPROVED |
| `ADMINISTRATIVE` | gün sınırı yok | — | — | DRAFT → submit anında direkt APPROVED (sadece Manager/Company Admin oluşturabilir) |
| `MATERNITY_LEAVE` | yasal süre | HR Specialist | Company Admin | DRAFT → **HR** → **Company Admin** → APPROVED |

> ⚠️ `ANNUAL_LEAVE` gün eşiği `approval-policy.leave.annual-leave-hr-threshold-days` ile değiştirilebilir (varsayılan: 3).

### 🟡 2. Expense Request (Masraf)

| category | Eşik | 1. Onaycı | 2. Onaycı | Akış |
| --- | --- | --- | --- | --- |
| `MEAL` | ≤ 2.000 TL | Manager | — | DRAFT → **Manager** → APPROVED |
| `MEAL` | > 2.000 TL | Manager | Finance Approver | DRAFT → **Manager** → **Finance** → APPROVED |
| `TRAVEL` | tutar fark etmez | Manager | Finance Approver | DRAFT → **Manager** → **Finance** → APPROVED |
| `ACCOMMODATION` | tutar fark etmez | Manager | Finance Approver | DRAFT → **Manager** → **Finance** → APPROVED |
| `EDUCATION` | tutar fark etmez | Manager | HR Specialist | DRAFT → **Manager** → **HR** → APPROVED |

> ⚠️ `MEAL` finans eşiği `approval-policy.expense.meal-finance-threshold` ile değiştirilebilir (varsayılan: 2000).

### 🔵 3. Equipment Request (Ekipman)

| ItemType | CostCategory | 1. Onaycı | 2. Onaycı | Akış |
| --- | --- | --- | --- | --- |
| `KEYBOARD`, `MOUSE`, `HEADSET`, `CABLE`, `OTHER` | `LOW` | Manager | — | DRAFT → **Manager** → APPROVED |
| `MONITOR`, `LAPTOP`, `DESKTOP_PC` | `HIGH` | Manager | IT Admin | DRAFT → **Manager** → **IT Admin** → APPROVED |

> Mapping `ItemType.costCategory()` metodunda `Map<ItemType, CostCategory>` ile sabit. Yeni ekipman tipi eklemek için enum'a satır eklemek yeterli.

---

## 🔄 Statü Mimarisi

İki katmanlı statü yönetimi:

### A. Talep Statüleri

| Status | Açıklama |
| --- | --- |
| `DRAFT` | Talep oluşturuldu, henüz submit edilmedi |
| `IN_APPROVAL` | Submit edildi, adımlar işleniyor |
| `APPROVED` | Tüm adımlar onaylandı — **terminal** |
| `REJECTED` | En az bir adım reddedildi — **terminal** |

### B. Adım Statüleri

| Status | Açıklama |
| --- | --- |
| `PENDING` | Aktif adım, sadece atanmış onaycı işlem yapabilir |
| `WAITING` | Sırasını bekleyen adımlar, önceki adım onaylanana kadar pasif |
| `APPROVED` | İlgili adım onaylandı |
| `REJECTED` | İlgili adım reddedildi — comment zorunlu |
| `SKIPPED` | Önceki adım reddedildiği için atlandı |

### Yaşam Döngüsü

```
   ┌────────┐  submit   ┌──────────────┐  approve  ┌──────────────┐  approve  ┌──────────┐
   │ DRAFT  │──────────▶│ IN_APPROVAL  │──────────▶│ IN_APPROVAL  │──────────▶│ APPROVED │
   └────────┘           │ step1:PEND   │           │ step2:PEND   │           └──────────┘
                        │ step2:WAIT   │           │ step2:APPR   │              terminal
                        └──────┬───────┘           └──────┬───────┘
                               │ reject                  │ reject
                               ▼                         ▼
                        ┌──────────────┐           ┌──────────────┐
                        │   REJECTED   │           │   REJECTED   │
                        │ step1:REJ    │           │ step1:APPR   │
                        │ step2:SKIP   │           │ step2:REJ    │
                        └──────────────┘           └──────────────┘
                          terminal                   terminal
```

> 📌 **Red kuyruğu:** Bir adım reddedildiğinde, aynı talebe bağlı `PENDING` veya `WAITING` durumundaki sonraki adımlar otomatik `SKIPPED` yapılır (`ApprovalServiceImpl.rejectStep()`).

---

## 🚀 Kurulum (Detaylı)

### Önkoşullar

| Bileşen | Sürüm | Not |
| --- | --- | --- |
| JDK | 17+ | `java -version` ile doğrula |
| Maven | 3.8+ | *opsiyonel* — Wrapper (`mvnw`) kendi Maven'ını indirir |
| MySQL | 8.x | Prod için. MySQL kurmak istemezsen H2 profile kullan |

### 1️⃣ Repoyu Klonla

```bash
git clone https://github.com/ErdoganHuseyin/dynamic-request-management-system.git
cd dynamic-request-management-system
```

> 🔀 Branch'ler:
> - `main` — En kararlı sürüm
> - `feature/approval-flow` — Aktif geliştirme branch'i

### 2️⃣ MySQL Hazırlığı

```sql
CREATE DATABASE request_management_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

> 💡 `application.properties` varsayılan: `root` / `admin123`. Değiştirmek için properties dosyasını güncelle.

### 3️⃣ Çalıştır

```bash
cd dynamic-request-system
./mvnw spring-boot:run         # Linux/Mac
mvnw.cmd spring-boot:run       # Windows
```

Uygulama `http://localhost:8080` üzerinde ayağa kalkar. Flyway V1 → V12 otomatik migrate eder ve demo verisi yükler.

### MySQL yoksa — H2 profile

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=h2
```

H2 in-memory modda çalışır, veriler uygulama kapandığında silinir. Demo verisi H2'de de V12 ile yüklenir.

### Jar olarak çalıştırma

```bash
./mvnw clean package
java -jar target/dynamic-request-system-0.0.1-SNAPSHOT.jar
```

---

## ⚙️ Konfigürasyon

`dynamic-request-system/src/main/resources/application.properties`:

```properties
spring.application.name=dynamic-request-system

# --- Veritabanı (MySQL) ---
spring.datasource.url=jdbc:mysql://localhost:3306/request_management_db?createDatabaseIfNotExist=true&serverTimezone=Europe/Istanbul
spring.datasource.username=root
spring.datasource.password=admin123
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# --- JPA / Hibernate ---
spring.jpa.hibernate.ddl-auto=validate       # Flyway şemayı yönettiği için sadece doğrulama
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect

# --- Flyway ---
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration

# --- Geçici: Mock Kullanıcı (X-User-Id header'ı override eder) ---
app.security.default-approver-id=1

# --- Onay Politika Eşikleri ---
approval-policy.leave.annual-leave-hr-threshold-days=3
approval-policy.expense.meal-finance-threshold=2000
```

---

## 🗃️ Veritabanı ve Migration'lar

Tüm şema değişiklikleri `src/main/resources/db/migration/` altında **versiyonlanmış SQL** ile yönetilir.

| Versiyon | Amaç |
| --- | --- |
| `V1` | `departments` tablosu |
| `V2` | `users` tablosu + `departments.manager_id` FK |
| `V3` | `roles` tablosu |
| `V4` | `user_roles` join tablosu (M:N) |
| `V5` | `requests` üst tablosu (JOINED inheritance kökü) |
| `V6` | `leave_requests` |
| `V7` | `expense_requests` |
| `V8` | `equipment_requests` |
| `V9` | `approval_steps` — sıralı onay adımları |
| `V10` | `completed_at` kolonu + optimistic lock altyapısı |
| `V11` | `companies` tablosu + `departments.company_id` FK (çoklu şirket) |
| `V12` | **Demo seed data** — 1 şirket, 1 departman, 6 rol, 5 kullanıcı |

### ER Şeması

```
              ┌────────────┐         ┌────────────┐         ┌────────────┐
              │ companies  │◀────────│ departments│         │   roles    │
              └────────────┘ 1     N └─────┬──────┘         └─────┬──────┘
                                          │ manager_id            │
                                          ▼ N                     ▼ N
              ┌────────────┐         ┌────────────┐         ┌────────────┐
              │   users    │────────▶│ approval_  │         │ user_roles │
              └─────┬──────┘  1   N  │   steps    │         └────────────┘
                    │ 1              └─────┬──────┘
                    ▼ N              ┌────┴──────┐
              ┌────────────┐         │  requests │
              │ requests   │────────▶│ (abstract)│
              └────────────┘         └─────┬─────┘
                                          │ JOINED inheritance
                              ┌───────────┼────────────┐
                              ▼           ▼            ▼
                     ┌────────────┐ ┌────────────┐ ┌────────────┐
                     │   leave_   │ │  expense_  │ │ equipment_ │
                     │  requests  │ │  requests  │ │  requests  │
                     └────────────┘ └────────────┘ └────────────┘
```

> 🆔 `JOINED` inheritance: `requests` ortak alanları tutar, alt tablolar tipe özgü alanları tutar. `request_type` discriminator ile polimorfik sorgular mümkün.

---

## 🧪 Testler

```bash
./mvnw test
```

### Test Sınıfları

| Test Sınıfı | Tür | Kapsam |
| --- | --- | --- |
| `LeaveApprovalFlowPolicyTest` | Unit | Yıllık izin eşik altı/üstü, idari izin (0 adım) |
| `ExpenseApprovalFlowPolicyTest` | Unit | Yemek eşik altı/üstü, eğitim (HR), seyahat/konaklama |
| `EquipmentApprovalFlowPolicyTest` | Unit | LOW (Manager), HIGH (Manager + IT Admin) |
| `ApproverResolverTest` | Unit | Departman yöneticisi çözümleme, aynı şirket filtresi, requester hariç tutma |
| `ApproverResolverScopeTest` | Unit | Çoklu şirket senaryoları |
| `ApprovalServiceImplTest` | Unit | Onay akışı, red akışı, kendi talebini onaylama engeli |
| `ApprovalHistoryTest` | Unit | Sıralı, reddedilmiş, skipped, null approver edge case'leri |
| `ConcurrentApprovalTest` | Integration | İki thread aynı anda onaylar — optimistic lock doğrulaması |
| `ApprovalControllerTest` | Unit | Controller sözleşmesi, `@NotBlank` validation |
| `XxxRequestServiceImplTest` | Unit | Servis implementasyonları için mock tabanlı testler |

> ✅ Tüm testler H2 in-memory üzerinde çalışır, gerçek MySQL bağlantısı gerektirmez.

---

## 📡 API Endpoint'leri

Tüm endpoint'ler `http://localhost:8080/api/...` altında. **Kimlik doğrulama (Spring Security) entegre değildir** — `X-User-Id` header'ı ile user değiştirilir, default `app.security.default-approver-id=1`.

### 🟢 Leave Request API

| Method | Endpoint | Açıklama | Status |
| --- | --- | --- | --- |
| `POST` | `/api/leave-requests` | Yeni izin talebi taslağı | `201 Created` |
| `POST` | `/api/leave-requests/{id}/submit` | Taslağı onay akışına gönder | `200 OK` |
| `GET` | `/api/leave-requests/{id}` | ID ile detay | `200 OK` |
| `GET` | `/api/leave-requests` | Mevcut kullanıcının tüm izin talepleri | `200 OK` |

### 🟡 Expense Request API

| Method | Endpoint | Açıklama | Status |
| --- | --- | --- | --- |
| `POST` | `/api/expense-requests` | Yeni masraf taslağı | `201 Created` |
| `POST` | `/api/expense-requests/{id}/submit` | Onaya gönder | `200 OK` |
| `GET` | `/api/expense-requests/{id}` | Detay | `200 OK` |
| `GET` | `/api/expense-requests` | Mevcut kullanıcının masrafları | `200 OK` |

### 🔵 Equipment Request API

| Method | Endpoint | Açıklama | Status |
| --- | --- | --- | --- |
| `POST` | `/api/equipment-requests` | Yeni ekipman taslağı | `201 Created` |
| `POST` | `/api/equipment-requests/{id}/submit` | Onaya gönder | `200 OK` |
| `GET` | `/api/equipment-requests/{id}` | Detay | `200 OK` |
| `GET` | `/api/equipment-requests` | Mevcut kullanıcının ekipman talepleri | `200 OK` |

### 🔐 Approval API

| Method | Endpoint | Açıklama | Status |
| --- | --- | --- | --- |
| `POST` | `/api/approval-steps/{id}/approve` | Adımı onayla (opsiyonel `comment`) | `200 OK` |
| `POST` | `/api/approval-steps/{id}/reject` | Adımı reddet (**comment zorunlu**) | `200 OK` |
| `GET` | `/api/approval-steps/pending` | Mevcut kullanıcının bekleyen adımları | `200 OK` |
| `GET` | `/api/approval-steps/requests/{requestId}/history` | Bir talebin onay geçmişi | `200 OK` |

### Örnek İstekler

```bash
# Yıllık izin oluştur
curl -X POST http://localhost:8080/api/leave-requests \
  -H "X-User-Id: 1" -H "Content-Type: application/json" \
  -d '{"leaveType":"ANNUAL_LEAVE","startDate":"2026-08-10","endDate":"2026-08-15","description":"Ailevi seyahat"}'

# Yemek masrafı
curl -X POST http://localhost:8080/api/expense-requests \
  -H "X-User-Id: 1" -H "Content-Type: application/json" \
  -d '{"category":"MEAL","amount":2500.00,"receiptDate":"2026-08-02","invoiceNumber":"FTR-2026-0001","description":"Müşteri yemeği"}'

# Laptop talebi
curl -X POST http://localhost:8080/api/equipment-requests \
  -H "X-User-Id: 1" -H "Content-Type: application/json" \
  -d '{"itemType":"LAPTOP","reason":"Mevcut laptop 6 yıllık, performans yetersiz"}'

# Onaylama
curl -X POST http://localhost:8080/api/approval-steps/15/approve \
  -H "X-User-Id: 2" -H "Content-Type: application/json" \
  -d '{"comment":"Planlı, onaylıyorum."}'

# Reddetme (comment zorunlu)
curl -X POST http://localhost:8080/api/approval-steps/15/reject \
  -H "X-User-Id: 2" -H "Content-Type: application/json" \
  -d '{"comment":"Bütçe dışı, bu ay onaylanamaz."}'
```

### ⚠️ Hata Yanıtları

Tüm hatalar standart `ErrorResponseDto` formatında döner:

```json
{
  "status": 400,
  "message": "Red açıklaması boş bırakılamaz.",
  "timestamp": "2026-08-03T11:30:00"
}
```

| HTTP | Anlamı | Tetikleyen |
| --- | --- | --- |
| `400 Bad Request` | Validation hatası | `@NotBlank` / `@NotNull` / `@Positive` ihlali |
| `403 Forbidden` | Yetkisiz işlem | Onay adımı size atanmamış, kendi talebinizi onaylıyorsunuz |
| `404 Not Found` | Kaynak yok | `RequestNotFoundException`, `UserNotFoundException`, olmayan endpoint |
| `409 Conflict` | Geçersiz durum | Taslak olmayan talebi submit etmek, zaten işlenmiş adımı onaylamak |
| `500 Internal Server Error` | Beklenmeyen hata | Global handler tarafından yakalanır |

---

## 🛠 Manuel Test (Postman)

`docs/postman/DynamicRequestSystem.postman_collection.json` dosyasını Postman'e import et. 6 klasörde 20+ hazır request:

- **01 — Health / Smoke** — Bağlantı testi
- **02 — Leave Request** — İzin oluştur/submit/get/list
- **03 — Expense Request** — Masraf akışı
- **04 — Equipment Request** — Ekipman akışı
- **05 — Approval Flow** — Onay/red/pending/history
- **06 — Negative Tests** — 400/403/404 senaryoları

### Environment ayarı

Postman'de `DRMS Local` adında environment oluştur:

| Variable | Value |
| --- | --- |
| `baseUrl` | `http://localhost:8080` |
| `currentUserId` | `1` |

User değiştirmek için environment'teki `currentUserId` değerini değiştir, tüm request'ler yeni user'la gider.

---

## 📂 Proje Yapısı

```
dynamic-request-management-system/
├── README.md                                ← Bu dosya
├── LICENSE                                  ← MIT Lisansı
├── docs/
│   └── postman/
│       └── DynamicRequestSystem.postman_collection.json
└── dynamic-request-system/                  ← Spring Boot modülü
    ├── pom.xml
    ├── mvnw / mvnw.cmd
    ├── .gitignore
    └── src/
        ├── main/
        │   ├── java/com/requestmanagement/system/
        │   │   ├── DynamicRequestSystemApplication.java
        │   │   ├── config/                  ← CurrentUserFilter
        │   │   ├── controller/              ← REST API
        │   │   ├── dto/                     ← Request/Response DTO
        │   │   ├── entity/                  ← JPA entity + enums
        │   │   ├── exception/               ← Custom exception + handler
        │   │   ├── mapper/                  ← Entity ↔ DTO
        │   │   ├── policy/                  ← Strategy Pattern
        │   │   ├── repository/              ← Spring Data JPA
        │   │   └── service/                 ← İş mantığı
        │   └── resources/
        │       ├── application.properties
        │       └── db/migration/            ← Flyway V1 → V12
        └── test/
            └── java/com/requestmanagement/system/
                ├── controller/
                ├── policy/impl/
                ├── service/
                └── service/impl/
```

---

## 💡 Projeden Notlar

### Problem

Kurumsal şirketlerde farklı tiplerdeki talepler (izin, masraf, ekipman…) genellikle sabit `if-else` blokları veya statik iş akışı motorları ile yönetilir. Yeni bir kural eklemek mevcut kodu kırmak anlamına gelir; yeni bir talep tipi eklemek için service/controller katmanlarına dokunmak gerekir.

### Çözüm

- **Talep tipi soyutlama** — Tüm talepler tek bir `Request` üst sınıfından `JOINED` inheritance ile türetilir
- **Onay akışı kural tabanlı** — `ApprovalFlowPolicy<T>` interface'i + her talep tipi için policy implementasyonu (Strategy Pattern)
- **Eşzamanlılık güvenliği** — `@Version` ile JPA optimistic locking
- **Çoklu şirket / departman kapsamı** — `ApproverResolver` departman → şirket hiyerarşisine göre çözümler, cross-company onay engellenir

### Öne Çıkan Teknik Kararlar

- JPA `JOINED` inheritance + `@DiscriminatorValue` ile tip güvenli polimorfik sorgular
- `@ConfigurationProperties("approval-policy")` ile eşik değerlerinin kod dışından yönetimi
- `GlobalExceptionHandler` (`@RestControllerAdvice`) ile merkezi hata yönetimi
- Bean Validation ile input kontrolü, reddetme comment zorunluluğu
- Flyway V1–V12 versiyonlu migration; test'te H2 + `create-drop`, prod'da MySQL + `validate`
- `CurrentUserFilter` ile `X-User-Id` header desteği — Spring Security öncesi multi-user test

### Test Yaklaşımı

- Unit testler policy sınıflarını ve resolver'ı tüm kombinasyonlarla kaplar
- Integration testler (`@SpringBootTest` + H2) uçtan uca submit → onay → red akışını doğrular
- `ConcurrentApprovalTest` optimistic lock davranışını gerçek thread'ler ile kanıtlar

---

## 🚧 Bilinen Sınırlamalar (v1.0)

Bu sürüm bilinçli olarak minimal tutulmuştur. Aşağıdaki özellikler mimari yapıyı bozmadan eklenebilir:

- 🔐 **Spring Security + JWT** — Şu an `X-User-Id` header'ı mock amaçlı kullanılıyor. Üretimde JWT tabanlı auth ile değiştirilmeli.
- ✏️ **DRAFT düzenleme/geri çekme** — Talep oluşturulduktan sonra submit öncesi düzenleme veya iptal endpoint'i yok
- 📧 **E-posta bildirimleri** — Onay/red olduğunda ilgili kişilere mail gönderimi yok
- 🗑 **Soft delete** — Talepler hard delete edilir, geri alma yok
- 📖 **OpenAPI/Swagger UI** — API dokümantasyonu için Swagger UI yok
- 💱 **Çoklu para birimi** — Sadece TRY destekleniyor
- 👨‍💼 **Admin paneli** — User/role/department yönetimi için UI yok
- 📊 **Raporlama** — Onay istatistikleri, departman bazlı rapor yok
- 🐳 **Docker Compose** — Tek komutla ayağa kalkan Docker setup yok
- 🔄 **Düzenleme revision'ları** — DRAFT düzenlendikçe eski hali tutulmuyor

> Her bir madde mevcut katmanlara izole şekilde eklenebilir — özellikle Strategy Pattern sayesinde yeni talep tipi eklemek daha kolay.





