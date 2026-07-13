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
| ANNUAL_LEAVE | > 3 gün | Manager | HR Specialist | İkisi de şart, biri reddederse DECLINED |
| CASUAL_LEAVE | Gün sınırı yok | Manager | — | Tek onay yeterli |
| SICK_LEAVE | Gün sınırı yok | — (Manager atlanır) | HR Specialist | Sağlık konusu doğrudan İK'ya gider, rapor kontrolü |
| ADMINISTRATIVE | Gün sınırı yok | — (Employee açamaz) | Company Admin | Rol kontrolü: Employee bu talebi oluşturursa sistem hata döner. Sadece Manager/Company Admin oluşturabilir, oluşturulduğu an APPROVED sayılır |
| MATERNITY_LEAVE | Yasal süre | — (Manager atlanır) | HR Specialist + Company Admin | İkisi de onay vermeli |
 
#### Onay Zinciri
 
- **Kısa süreli Annual Leave (≤3 gün) / Casual Leave:** `DRAFT` → `PENDING_MANAGER` → `APPROVED` (Manager reddederse `DECLINED`)
- **Uzun süreli Annual Leave (>3 gün):** `DRAFT` → `PENDING_MANAGER` → `PENDING_HR` → `APPROVED` (Manager veya HR reddederse `DECLINED`)
- **Maternity Leave:** `DRAFT` → `PENDING_HR` → `PENDING_ADMIN` → `APPROVED` (HR veya Company Admin  reddederse `DECLINED`)
- **Sick Leave:** `DRAFT` → `PENDING_HR` (Manager atlanır) → `APPROVED` (HR reddederse `DECLINED`)
- **Administrative Leave:** `DRAFT` → submit edildiği an `APPROVED` (sadece Manager/Company Admin oluşturabilir, ekstra onay adımı yok)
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
 
#### Onay Zinciri
 
- **Düşük tutarlı Meal (≤2.000 TL):** `DRAFT` → `PENDING_MANAGER` → `APPROVED` (reddedilirse `DECLINED`)
- **Yüksek tutarlı Meal / Travel / Accommodation:** `DRAFT` → `PENDING_MANAGER` → `PENDING_FINANCE` → `APPROVED` (Manager veya Finance reddederse `DECLINED`)
- **Education:** `DRAFT` → `PENDING_MANAGER` → `PENDING_HR` → `APPROVED` (Manager veya HR reddederse `DECLINED`)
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
| HIGH | Manager | IT Admin | Manager onaylayınca IT Admin onayına düşer (PENDING_IT_ADMIN) |
 
> Not: itemType → Maliyet Kategorisi eşleşmesi kod içinde sabit bir `Map<ItemType, CostCategory>` ile
> tutulur. Yeni bir ekipman tipi eklemek sadece bu mapping'e satır eklemektir, mevcut kod değişmez.
 
#### Onay Zinciri
 
- **LOW maliyet:** `DRAFT` → `PENDING_MANAGER` → `APPROVED` (reddedilirse `DECLINED`)
- **HIGH maliyet:** `DRAFT` → `PENDING_MANAGER` → `PENDING_IT_ADMIN` → `APPROVED` (Manager veya IT Admin reddederse `DECLINED`)


## 5. Genel Statü Akışı 
  
| Status | Açıklama |
|---|---|
| DRAFT | Talep oluşturuldu, henüz submit edilmedi. Kullanıcı bu aşamada alanları düzenleyebilir. |
| PENDING_MANAGER | Submit edildi, Manager onayı bekliyor. |
| PENDING_HR | HR Specialist onayı bekliyor (Manager onayından sonra, ya da bazı akışlarda doğrudan). |
| PENDING_ADMIN | Company Admin onayı bekliyor (yalnızca Maternity Leave'de, HR'dan sonra). |
| PENDING_FINANCE | Finance Approver onayı bekliyor (Manager onayından sonra). |
| PENDING_IT_ADMIN | IT Admin onayı bekliyor (Manager onayından sonra). |
| APPROVED | Süreç tamamlandı, talep onaylandı. (Terminal statü) |
| DECLINED | Herhangi bir aşamada reddedildi, açıklama zorunlu. (Terminal statü, süreç kilitlenir) |
 
**Genel yaşam döngüsü mantığı:**
1. Kullanıcı talebi oluşturur → `DRAFT` (bu aşamada kaydedilebilir, düzenlenebilir, henüz kimseye görünmez)
2. Kullanıcı **submit** eder → talebin türüne/alt türüne göre 4.1-4.3'teki ilgili akış devreye girer, ilk `PENDING_*` statüsüne geçilir (Administrative Leave istisnası: submit anında direkt `APPROVED`)
3. Her `PENDING_*` aşamasında yetkili kişi ya onaylar (bir sonraki `PENDING_*` statüsüne ya da `APPROVED`'a geçilir) ya da reddeder (`DECLINED`, süreç orada biter)
4. `APPROVED` ve `DECLINED` **terminal statülerdir** — bu noktadan sonra talep değişmez 
 