# Dinamik Talep ve Onay Yönetim Sistemi — Proje Kapsam Planı
 
## 1. Amaç
Şirket çalışanlarının farklı türde talepler (izin, masraf, ekipman vb.) oluşturabildiği,
her talep tipinin kendi onay kurallarına ve onay zincirine sahip olduğu bir
Spring Boot backend sistemi geliştirilecektir.
 
## 2. Roller (Roles)
 
| Rol | Açıklama |
|---|---|
| Employee | Talep oluşturan normal çalışan |
| Manager | Kendi ekibindeki taleplerin ilk onaycısı |
| HR Specialist | İzinle ilgili özel durumlarda ek onay verir |
| Finance Approver | Masraf taleplerini onaylar |
| IT Admin | Ekipman / erişim taleplerini onaylar |
| Company Admin | Üst yönetim; idari izin ve doğum izni gibi özel durumlarda son onayı verir |
 
> Not: Bir kullanıcının birden fazla rolü olabilir (örn. bir Manager aynı zamanda Employee'dir).
 
## 3. Talep Tipleri
1. Leave Request (İzin Talebi)
2. Expense Request (Masraf Talebi)
3. Equipment Request (Ekipman Talebi)
## 4. Talep Tipleri Tanıtımı
 
### 4.1 Leave Request (İzin Talebi)
 
| leaveType | Açıklama |
|---|---|
| ANNUAL_LEAVE | Yıllık izin — uzun süreli tatil/dinlenme amaçlı temel izin |
| CASUAL_LEAVE | Mazeret izni — ani gelişen kişisel işler, resmi işlemler, evlilik/babalık gibi özel durumlar |
| SICK_LEAVE | Hastalık izni — doktor raporuyla belgelenen sağlık izni |
| ADMINISTRATIVE | İdari izin — şirket yönetiminin verdiği, çalışan izninden düşmeyen özel izin |
| MATERNITY_LEAVE | Doğum izni — yasal, uzun süreli izin |
 
**Fields (kullanıcı girdisi):**
- leaveType: `Enum` (yukarıdaki tablo)
- startDate: `Date`
- endDate: `Date`
- description: `String` (zorunlu, gerekçe)
- totalDays: `Integer` — **sistem hesaplar**, kullanıcı girmez
#### İş Kuralları
 
| leaveType | Eşik / Kural | 1. Onaycı | 2. Onaycı | Not |
|---|---|---|---|---|
| ANNUAL_LEAVE | ≤ 3 gün | Manager | — | Manager onaylarsa direkt APPROVED |
| ANNUAL_LEAVE | > 3 gün | Manager | HR Specialist | İkisi de şart, biri reddederse REJECTED|
| CASUAL_LEAVE | Gün sınırı yok | Manager | — | Tek onay yeterli |
| SICK_LEAVE | Gün sınırı yok | HR Specialist | — | Sağlık konusu doğrudan İK'ya gider, rapor kontrolü |
| ADMINISTRATIVE | Gün sınırı yok | — | — | Rol kontrolü: Employee bu talebi oluşturursa sistem hata döner. Sadece Manager/Company Admin oluşturabilir, oluşturulduğu an APPROVED sayılır |
| MATERNITY_LEAVE | Yasal süre | HR Specialist | Company Admin | İkisi de onay vermeli |
 
#### Onay Zinciri (Dinamik Adım Akışı)

- **Kısa süreli Annual Leave (≤3 gün) / Casual Leave:** 
  `DRAFT` → `submit()` → 1. Adım (`MANAGER`: `PENDING`) → Onay: `APPROVED` (Red: `REJECTED`)

- **Uzun süreli Annual Leave (>3 gün):** 
  `DRAFT` → `submit()` → 1. Adım (`MANAGER`: `PENDING`), 2. Adım (`HR_SPECIALIST`: `WAITING`) → 1. Adım Onaylanırsa 2. Adım `PENDING` olur → İkisi de Onaylarsa: `APPROVED` (Herhangi biri reddederse: Reddedilen adım `REJECTED`, sonraki adımlar `SKIPPED`, Talep: `REJECTED`)

- **Maternity Leave:** 
  `DRAFT` → `submit()` → 1. Adım (`HR_SPECIALIST`: `PENDING`), 2. Adım (`COMPANY_ADMIN`: `WAITING`) → Sırayla Onay: `APPROVED` (Herhangi biri reddederse: `REJECTED`)

- **Sick Leave:** 
  `DRAFT` → `submit()` → 1. Adım (`HR_SPECIALIST`: `PENDING`) *(Manager atlanır)* → Onay: `APPROVED` (Red: `REJECTED`)

- **Administrative Leave:** 
  `DRAFT` → `submit()` → Doğrudan `APPROVED` *(Sadece Manager/Company Admin oluşturabilir, onay adımı oluşturulmaz)*

### 4.2 Expense Request (Masraf Talebi)
 
| category | Açıklama |
|---|---|
| MEAL | Yemek masrafı — iş yemeği, fazla mesai yemeği |
| TRAVEL | Yol/ulaşım masrafı — taksi, uçak, otobüs, yakıt |
| ACCOMMODATION | Konaklama masrafı — iş seyahatinde otel |
| EDUCATION | Eğitim/sertifika masrafı — online kurs, teknik eğitim, sertifika sınavı |
 
**Fields (kullanıcı girdisi):**
- category: `Enum` (yukarıdaki tablo)
- amount: `BigDecimal` (yalnızca TRY — çoklu para birimi MVP kapsamı dışı)
- receiptDate: `Date`
- invoiceNumber: `String`
- description: `String`
#### İş Kuralları
 
| category | Eşik / Kural | 1. Onaycı | 2. Onaycı | Not |
|---|---|---|---|---|
| MEAL | ≤ 2.000 TL | Manager | — | Direkt APPROVED |
| MEAL | > 2.000 TL | Manager | Finance Approver | Bütçe kontrolü |
| TRAVEL | Tutar farketmez | Manager | Finance Approver | Her zaman çift onay |
| ACCOMMODATION | Tutar farketmez | Manager | Finance Approver | Her zaman çift onay |
| EDUCATION | Tutar farketmez | Manager | HR Specialist | Finans yerine İK — eğitim bütçesini İK yönetir |
 
#### Onay Zinciri (Dinamik Adım Akışı)

- **Düşük tutarlı Meal (≤2.000 TL):** 
  `DRAFT` → `submit()` → 1. Adım (`MANAGER`: `PENDING`) → Onay: `APPROVED` (Red: `REJECTED`)

- **Yüksek tutarlı Meal / Travel / Accommodation:** 
  `DRAFT` → `submit()` → 1. Adım (`MANAGER`: `PENDING`), 2. Adım (`FINANCE_APPROVER`: `WAITING`) → Sırayla Onay: `APPROVED` (Herhangi biri reddederse: `REJECTED`)

- **Education:** 
  `DRAFT` → `submit()` → 1. Adım (`MANAGER`: `PENDING`), 2. Adım (`HR_SPECIALIST`: `WAITING`) → Sırayla Onay: `APPROVED` (Herhangi biri reddederse: `REJECTED`)
### 4.3 Equipment Request (Ekipman Talebi)
 
| itemType | Maliyet Kategorisi |
|---|---|
| KEYBOARD, MOUSE, HEADSET, CABLE | LOW |
| MONITOR, LAPTOP, DESKTOP_PC | HIGH |
| OTHER | LOW (varsayılan) |
 
**Fields (kullanıcı girdisi):**
- itemType: `Enum` (yukarıdaki tablo — serbest metin yerine seçilebilir liste, yazım hatası riskini önler)
- reason: `String` (gerekçe)
#### İş Kuralları
 
| Maliyet Kategorisi | 1. Onaycı | 2. Onaycı | Not |
|---|---|---|---|
| LOW | Manager | — | Direkt APPROVED |
| HIGH | Manager | IT Admin | Manager onaylayınca IT Admin onayına düşer|
 
> Not: itemType → Maliyet Kategorisi eşleşmesi kod içinde sabit bir `Map<ItemType, CostCategory>` ile
> tutulur. Yeni bir ekipman tipi eklemek sadece bu mapping'e satır eklemektir, mevcut kod değişmez.
 
#### Onay Zinciri (Dinamik Adım Akışı)

- **LOW Maliyet:** 
  `DRAFT` → `submit()` → 1. Adım (`MANAGER`: `PENDING`) → Onay: `APPROVED` (Red: `REJECTED`)

- **HIGH Maliyet:** 
  `DRAFT` → `submit()` → 1. Adım (`MANAGER`: `PENDING`), 2. Adım (`IT_ADMIN`: `WAITING`) → Sırayla Onay: `APPROVED` (Herhangi biri reddederse: `REJECTED`)


## 5. Genel Statü Mimarisi ve Akışı

Sistemde statüler **Talep Statüsü (`RequestStatus`)** ve **Adım Statüsü (`ApprovalStepStatus`)** olmak üzere iki katmanlı olarak yönetilir.

### A. Talep Statüleri (`RequestStatus`)
Talebin genel yaşam döngüsünü ifade eder:

| Status | Açıklama |
|---|---|
| **DRAFT** | Talep oluşturuldu, henüz submit edilmedi. Kullanıcı bu aşamada alanları düzenleyabilir. |
| **IN_APPROVAL** | Talep submit edildi ve onay zinciri (`ApprovalStep` adımları) oluşturuldu. En az bir adım onay bekliyor. |
| **APPROVED** | Onay zincirindeki tüm adımlar başarıyla onaylandı (veya idari izin gibi doğrudan onaylanan durumlar). Terminal statü. |
| **REJECTED** | Onay zincirindeki adımlardan en az biri reddedildi. Terminal statü, süreç kilitlenir. |

### B. Onay Adımı Statüleri (`ApprovalStepStatus`)
Talebe bağlı her bir `ApprovalStep` adımının durumunu ifade eder:

| Step Status | Açıklama |
|---|---|
| **PENDING** | Onay sırası gelen aktif adım. Yalnızca bu adımdaki `assignedApprover` işlem yapabilir. |
| **WAITING** | Onay zincirinde sırasını bekleyen sonraki adımlar. İlk adım onaylanana kadar pasiftir. |
| **APPROVED** | İlgili adım onaycı tarafından onaylandı. |
| **REJECTED** | İlgili adım onaycı tarafından reddedildi (Açıklama/comment zorunludur). |
| **SKIPPED** | Herhangi bir önceki adım reddedildiği için iptal edilen ve atlanan adımlar. |

---

### Genel Yaşam Döngüsü Mantığı

1. **Oluşturma (`DRAFT`):** Kullanıcı talebi oluşturur. Bu aşamada kaydedilebilir, düzenlenebilir, henüz kimseye görünmez.
2. **Onaya Gönderme (`submit`):**
   * Talep `IN_APPROVAL` statüsüne geçer.
   * Talep tipine göre dinamik `ApprovalStep` adımları oluşturulur.
   * 1. adım **`PENDING`**, varsa 2. ve sonraki adımlar **`WAITING`** olarak başlatılır.
   * *(İstisna: `ADMINISTRATIVE` izni submit edildiği an adım oluşturulmaz, direkt `APPROVED` olur).*
3. **Sıralı Onay Akışı:**
   * Atanmış onaycı (`assignedApprover`) adımı onaylarsa; adım **`APPROVED`** olur, sıradaki `WAITING` adım **`PENDING`** durumuna çekilir.
   * Son adım da onaylandığında talebin genel statüsü **`APPROVED`** olur.
4. **Red Durumu:**
   * Onaycılardan biri adımı reddederse; o adım **`REJECTED`** olur, sırasını bekleyen tüm sonraki adımlar **`SKIPPED`** olarak kapatılır ve talebin genel statüsü **`REJECTED`** olur.
5. **Terminal Statüler:** `APPROVED` ve `REJECTED` aşamasına gelen talepler üzerinde tekrar işlem yapılamaz.