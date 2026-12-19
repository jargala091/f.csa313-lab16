# Лаб 16 — Эцсийн нэгтгэсэн даалгавар

- **Овог нэр:** О. Оюунжаргал
- **Оюутны код:** B232270019
- **Хичээл:** F.CSA313 Программ хангамжийн чанарын баталгаа ба тест (2026)

`results/versions.txt`:

```
openjdk version "17.0.20.1" 2026-08-18
OpenJDK Runtime Environment Temurin-17.0.20.1+1 (build 17.0.20.1+1)
OpenJDK 64-Bit Server VM Temurin-17.0.20.1+1 (build 17.0.20.1+1, mixed mode, sharing)
Apache Maven 3.9.16 (2bdd9fddda4b155ebf8000e807eb73fd829a51d5)
Maven home: C:\Program Files\apache-maven-3.9.16
Java version: 17.0.20.1, vendor: Eclipse Adoptium, runtime: C:\Program Files\Eclipse Adoptium\jdk-17.0.20.101-hotspot
Default locale: en_US, platform encoding: Cp1252
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

Сэдэв: кино театрын тасалбарын үнийн логик `TicketPricing`. Спецификаци нь Javadoc-д бичигдсэн, хэрэгжүүлэлт нь түүнээс хэд хэдэн газар зөрдөг.

## Ажлын урсгал

1. **Тест дизайн** — [`test-design.md`](test-design.md): basePrice-д 6, finalPrice-д 6 EP анги, 8 зааг, 22 мөр тестийн төлөвлөгөө. Тестээс өмнө тусдаа commit-оор орсон.
2. **Хамгаалагдсан main** — `main` дээрх ruleset: PR заавал, `build` check ногоон байх, force push хориотой, bypass хоосон. Шууд push татгалзсаныг `results/direct-push-rejected.txt` харуулна.
3. **PR #1** (`feature/spec-tests`) — спецификацийн тестүүд → улаан CI → алдаа бүрийг тусдаа commit-оор засах → ногоон → merge.
4. **PR #2** (`feature/mutation`) — PIT mutation score хэмжих, нэмэлт тест, README.

## Эхлэлийн байдал

| Файл | Үр дүн |
|------|--------|
| `results/mvn-verify-start.txt` | Tests run: 8, Failures: 0, BUILD SUCCESS |
| `results/jacoco-start.csv` | LINE_MISSED = 0, LINE_COVERED = 18 (мөрийн хамралт 100%) |
| `results/pit-start.txt` | Generated 31 mutations Killed 23 (74%) |

Мөрийн хамралт 100% байсан ч код спецификациас зөрж байсан — хамралт нь "мөр ажилласан" гэдгийг л хэмждэг, "үр дүн зөв" гэдгийг биш.

## PR #1 — Олдсон алдаанууд

`results/mvn-test-red.txt`: **Tests run: 30, Failures: 9**, BUILD FAILURE. Унасан тест 9 боловч кодын өөр өөр **3 байрлалд** алдаа байна.

| Алдаа № | Мөр / код | Спецификаци | Барьсан тест (`results/mvn-test-red.txt`) | Төрөл |
|---|---|---|---|---|
| 1 | `TicketPricing.java:36` `if (age <= 6) { return 0; }` | Үнэгүй нь зөвхөн 0-5 нас; 6 нас хүүхдийн үнэ 5000 | `basePriceAtAgeBoundaries` (6, 5000): `expected: <5000> but was: <0>`; `finalPriceMatchesSpecification` (6, false, 10, 4250): `expected: <4250> but was: <0>` | Зааг (off-by-one, 5/6) |
| 2 | `TicketPricing.java:42` `if (age > 65) { return 4000; }` | Ахмадын үнэ 65 наснаас эхэлнэ (65-120) | `basePriceAtAgeBoundaries` (65, 4000): `expected: <4000> but was: <10000>`; `finalPriceMatchesSpecification` (65, true, 9, 4800): `expected: <4800> but was: <10500>` | Зааг (`>` vs `>=`, 64/65) |
| 3 | `TicketPricing.java:55` `price = price + price / 20;` | Амралтын өдөр суурь үнэ дээр 20% нэмэгдэл | `finalPriceMatchesSpecification` (40, true, 1, 12000): `expected: <12000> but was: <10500>`; мөн (10, true, 1), (90, true, 1), (40, true, 10), (10, true, 10) | Тогтмол утга (`/ 20` = 5%) |

Засварууд (зөвхөн `src/main`, алдаа тус бүр нэг commit):

- `fix(bug-1)`: `age <= 6` → `age <= 5` — улаан тест 9 → 7
- `fix(bug-2)`: `age > 65` → `age >= 65` — улаан тест 7 → 6
- `fix(bug-3)`: `price + price / 20` → `price * 120 / 100` — улаан тест 6 → 0

`results/mvn-verify-fixed.txt`: **Tests run: 30, Failures: 0**, `All coverage checks have been met`, `BUILD SUCCESS`

## PR #2 — Mutation testing (PIT, STRONGER mutators)

| Хэмжилт | Файл | Үр дүн |
|---------|------|--------|
| Эхлэл (starter код + 8 тест) | `results/pit-start.txt` | Generated 31 mutations Killed 23 (74%) |
| PR #1-ийн дараа | `results/pit-before.txt` | Generated 31 mutations Killed 31 (100%) |
| PR #2-ын дараа | `results/pit-after.txt` | Generated 31 mutations Killed 31 (100%) |

PR #1-ийн дараа PIT-ийн бүх 31 мутант аль хэдийн үхсэн (амьд мутант 0). Шалтгаан: PR #1-ийн тест бүр зааг утгыг хоёр талаас нь (5/6, 17/18, 64/65, 120/121, 0/1, 9/10) яг утгаар шалгадаг тул `<` ↔ `<=` болгох, нөхцөлийг урвуулах/устгах, буцаах утгыг 0 болгох, `*` ↔ `/` солих мутант бүр ядаж нэг тестийг улаан болгосон. Эхлэлийн Generated 31 mutations Killed 23 (74%)-д амьд үлдсэн 8 мутантын 5 нь ConditionalsBoundaryMutator (`<` ↔ `<=`), 2 нь RemoveConditionalMutator, 1 нь MathMutator байсан (`results/pit-start.txt`) — ихэнх нь яг заагийн мутант байсан нь харагдана. PR #2-ын нэмэлт тестүүд score-ийг өөрчлөөгүй ч ирээдүйн өөрчлөлтөд (жишээ нь хөнгөлөлтийн дарааллыг солих) хамгаалалт болно.

PR #2-д нэмсэн `TicketPricingMutationTest` (14 тохиолдол):

- `everyAgeClassWithEveryModifier` — насны зааг бүрийг (0, 5, 17, 18, 64, 120) weekend × groupSize хослолоор шалгана. Нэмэгдэл эсвэл хөнгөлөлтийн нөхцөлийг устгасан/урвуулсан мутант аль ч насны ангид амьд үлдэхгүй.
- `discountAppliedAfterSurcharge` — хөнгөлөлт нэмэгдлийн дараах үнээс тооцогдохыг шалгана (дарааллыг сольсон өөрчлөлтийг барина).
- `largeGroupStillFifteenPercent` — `groupSize >= 10` нь зөвхөн 10 дээр биш дээш бүх утгад үйлчилнэ.
- `finalPriceRejectsInvalidAge`, `negativeGroupRejected` — exception-ий замууд finalPrice-аар дамжин ажиллана.

## Starter-ийн 8 тест яагаад юу ч олоогүй вэ

Бүх утга нь ангийн дунджаас (3, 12, 30, 70 нас) авсан тул 6 ба 65 насны заагт нуугдсан 1, 2-р алдаа хэзээ ч ажиллаагүй. `weekendCostsMore` нь зөвхөн "үнэ нэмэгдсэн" гэдгийг шалгадаг сул assert: 10500 > 10000 үнэн тул 5%-ийн нэмэгдэл ч давсан.

## Self-review

PR #1 дээр `review-checklist.md`-ийн чиглэлээр inline сэтгэгдлүүд бичсэн (1. Зөв байдал — int хуваалт; 2. Тестүүд — сул assert; 3. Уншигдах байдал — давхардсан exception тест).

## Дүгнэлт

Equivalence partitioning нь ажиллах ангиудыг тогтоож өгсөн бол алдаа бүрийг яг boundary value analysis барьсан: 1, 2-р алдаа 5/6 ба 64/65-ийн зааг дээр, 3-р алдаа weekend=true үед нэмэгдлийн яг хэмжээг шалгасан тестэд илэрсэн. Starter-ийн 8 тест ангийн дундаас утга авч, амралтын өдрийг зөвхөн "их эсэх"-ээр шалгадаг байсан тул 100% мөрийн хамралттай мөртлөө нэг ч алдаа олоогүй. Мөрийн хамралт нь тест ямар мөрийг ажиллуулсныг хэмждэг бол mutation score нь тест кодын өөрчлөлтийг ялгаж чадах эсэхийг хэмждэг; эхлэлийн PIT-ийн үр дүн үүнийг харуулсан. Тест дизайныг кодоос өмнө тусдаа commit хийсэн нь хүлээгдэх утгыг спецификациас тооцоход тусалсан, кодын буруу зан төлөвийг "зөв" гэж хуулах эрсдэлийг бууруулсан. Нэг алдаа хэд хэдэн тестийг унагаасан тул алдааны тоог тестийн тоогоор биш, кодын байрлалаар тоолсон. Алдаа бүрийг тусдаа commit-оор зассан нь CI-ийн улаанаас ногоон болох түүхийг алхам алхмаар харуулж, аль засвар аль тестийг ногоон болгосныг тодорхой болгосон. Branch protection нь main руу шууд push хийхийг хориглож, бүх өөрчлөлтийг ногоон CI-тай PR-аар оруулахыг баталгаажуулсан. Бодит ажилд энэ урсгалыг шаардлагаас зааг утгын хүснэгт гаргах, засвараас өмнө алдааг барих тест бичих, CI-д хамралт болон mutation score-ийг хамт хянах байдлаар хэрэглэнэ.
