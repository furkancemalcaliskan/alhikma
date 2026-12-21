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

## Reviewed additions

Chapter IDs and the first and last hadith texts were matched to the Arabic edition before restoring these headings. The Bukhari reference is the Sultaniyya edition. The Nasa’i reference is Dar al-Risala al-‘Alamiyya, first edition, 1439 AH / 2018 CE. The new translations render the edition heading and retain the existing title in languages that already have one.

| Chapter ID | Hadith range | Languages added | Edition evidence |
| --- | --- | --- | --- |
| `bukhari_b7_c1` | 334–335 | ar, en, bn, fr, tr, ur | [Sultaniyya, heading](https://shamela.ws/book/1681/573) |
| `bukhari_b51_c1` | 2566–2567 | ar, tr, ur | [Sultaniyya, heading](https://shamela.ws/book/1681/4074) |
| `bukhari_b64_c69` | 4366–4367 | ar, en, bn, fr, tr, ur | [Sultaniyya, heading](https://shamela.ws/book/1681/6395) |
| `bukhari_b65_c257` | 4781 | ar, en, bn, fr, tr | [Sultaniyya, heading](https://shamela.ws/book/1681/7062) |
| `bukhari_b65_c322` | 4882–4883 | ar, en, bn, fr, tr | [Sultaniyya, heading](https://shamela.ws/book/1681/7225) |
| `bukhari_b65_c356` | 4921 | ar, en, bn, fr, tr | [Sultaniyya, heading](https://shamela.ws/book/1681/7297) |
| `bukhari_b65_c390` | 4959 | ar, en, bn, fr, tr | [Sultaniyya, heading](https://shamela.ws/book/1681/7380) |
| `bukhari_b65_c392` | 4961 | ar, en, bn, fr, tr | [Sultaniyya, heading](https://shamela.ws/book/1681/7383) |
| `bukhari_b65_c400` | 4971 | ar, en, bn, fr, tr | [Sultaniyya, heading](https://shamela.ws/book/1681/7408) |
| `nasai_b6_c1` | 494 | ar, tr, ur | [Dar al-Risala al-‘Alamiyya, heading](https://shamela.ws/book/1339/440) |
| `nasai_b19_c1` | 1556 | ar, en, bn, fr, tr, ur | [Dar al-Risala al-‘Alamiyya, heading](https://shamela.ws/book/1339/1239) |

The five Bukhari continuation records listed above use editorial untitled-chapter labels in Arabic, English, Bengali, French, Turkish, and Urdu. The labels preserve the existing sections and identify the absence of a separate source heading. For unverified records the reader displays an unavailable-title label when the selected reading mode has no substantive heading.

| Language | Rows added or corrected | Remaining gaps under the baseline rule |
| --- | ---: | ---: |
| Arabic | 16 | 276 |
| English | 14 | 121 |
| Bengali | 14 | 2397 |
| French | 14 | 194 |
| Turkish | 16 | 3831 |
| Urdu | 10 | 5344 |

The first update covers 16 additional chapters across all six languages. Of 13,901 chapters, 7,688 had a gap in at least one language under the baseline rule after that update, and 46 had a gap in all six languages. Package generation verifies that chapter IDs, hadith rows, references, and chapter introductions are preserved. The app upgrades its bundled Arabic and English titles in place.

## Second reviewed batch

This batch adds or corrects 122 rows. It includes 26 English translations of existing substantive Arabic titles, 19 Turkish and Urdu translations of existing Arabic titles, 35 verified matches to titles already in the packages, and six labels each for seven sections without a distinct Bukhari heading. An existing localized title is reused across collections only when both the Arabic and English titles match and the available rendered title is unambiguous. Within one book, an identical non-contextual Arabic title is sufficient. Existing titles with hadith or Quran links are excluded from reuse.

| Chapter ID | Al-Bukhari hadith range | Sultaniyya heading evidence |
| --- | --- | --- |
| `bukhari_b2_c11` | 18 | [Edition page](https://shamela.ws/book/1681/37) |
| `bukhari_b2_c39` | 51 | [Edition page](https://shamela.ws/book/1681/97) |
| `bukhari_b8_c55` | 435–437 | [Edition page](https://shamela.ws/book/1681/733) |
| `bukhari_b30_c35` | 1945 | [Edition page](https://shamela.ws/book/1681/3101) |
| `bukhari_b58_c18` | 3181–3183 | [Edition page](https://shamela.ws/book/1681/5019) |
| `bukhari_b64_c5` | 3954 | [Edition page](https://shamela.ws/book/1681/5957) |
| `bukhari_b64_c82` | 4421–4423 | [Edition page](https://shamela.ws/book/1681/6461) |

The reader filters the bare Tirmidhi headings containing only the word “chapter” and punctuation. It also filters legacy Urdu rows whose text says the heading is missing. Under the baseline rule, 7,639 chapters still have a gap in at least one language and 39 have a gap in all six languages. The remaining 88 English gaps have no independently verified Arabic heading, including the two Tirmidhi punctuation labels. Downloadable pack versions after this update are Bengali 3, French 3, Turkish 8, and Urdu 3.
