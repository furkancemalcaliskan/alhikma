# Hadith chapter title audit

The baseline covers 13,901 distinct chapter IDs in the app's bundled collection assets on Al-Hikma `df807fc` and their titles in the four downloadable packs on alhikma-content `2f95aea`. The join uses the existing chapter ID and language. It counts blank or missing titles separately from bare section labels such as “Chapter:”, “Bâb”, and “باب”, ignoring markup, Arabic vowel marks, and direction marks for classification. This measures title coverage. Edition verification is required independently of whether a title is present.

| Language | Title present | Blank or missing | Section label only |
| --- | ---: | ---: | ---: |
| Arabic | 13609 | 3 | 289 |
| English | 13766 | 47 | 88 |
| Bengali | 11490 | 2411 | 0 |
| French | 13693 | 117 | 91 |
| Turkish | 10054 | 3733 | 114 |
| Urdu | 8547 | 5354 | 0 |

7,704 chapters have a gap in at least one language under this rule. 292 of these lack an Arabic title. 238 of those have a candidate in at least one other package, and 54 have no substantive title across the six packages. Muwatta Malik and Nawawi’s Forty Hadith have no chapter records in this baseline.

## Edition checks

The Sultaniyya edition groups Al-Bukhari 1–7 under one named chapter in the Book of the Beginning of Revelation. Five catalog sections in that range have no additional heading in this edition. Keep their chapter IDs and hadith assignments and record the absence of a distinct source heading.

| Chapter ID | Al-Bukhari hadith | Edition evidence |
| --- | --- | --- |
| `bukhari_b1_c2` | 2 | [Sultaniyya, volume 1, pp. 6–7](https://shamela.ws/book/1681/11) |
| `bukhari_b1_c3` | 3–4 | [Sultaniyya, volume 1, p. 7](https://shamela.ws/book/1681/12), [pp. 7–8](https://shamela.ws/book/1681/13) |
| `bukhari_b1_c4` | 5 | [Sultaniyya, volume 1, p. 8](https://shamela.ws/book/1681/14) |
| `bukhari_b1_c5` | 6 | [Sultaniyya, volume 1, p. 8](https://shamela.ws/book/1681/15) |
| `bukhari_b1_c6` | 7 | [Sultaniyya, volume 1, p. 8 onward](https://shamela.ws/book/1681/16) |

The in-app label for unavailable titles covers missing rows and legacy placeholders. It makes no claim about an edition. The remaining corpus work is to check candidate Arabic headings by chapter and hadith range, document sections without a separate source heading, and add the reviewed localized titles through the existing chapter translation rows.
