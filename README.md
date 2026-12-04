# JEE Tracker (JEE Main 2027)

An offline-first Material 3 (Material You) Android application built with Kotlin, Jetpack Compose, Room, and Preferences DataStore to track JEE Main 2027 syllabus completion, revision readiness, and daily study pace.

## Syllabus Source

- **Exam:** JEE (Main) 2027 — Paper 1 (B.E./B.Tech.)
- **Official Source:** National Testing Agency (NTA)
  - Portal: `https://jeemain.nta.nic.in/syllabus/`
  - Information Bulletin (Session 1): `https://cdnbbsr.s3waas.gov.in/s3ntaedun/uploads/2026/10/2026-10-24-19.pdf`
- **Date Fetched:** `2026-11-24`
- **Default Exam Date:** `2027-01-20` (JEE Main 2027 Session 1 scheduled for January 20–24 & 28, 2027; editable inside Settings).
- **Official NTA Units:** **54**
  - **Physics:** 20 official units, expanded into **33 study chapters**
  - **Chemistry:** 20 official units, expanded into **31 study chapters** grouped into **Physical**, **Inorganic**, and **Organic**
  - **Maths:** 14 official units, expanded into **26 study chapters**
- **Total Study Chapters:** **90**

The tracker separates combined NTA units into smaller study chapters (for example, Coordinate Geometry is split into Coordinate Basics, Straight Lines, Circles, and Conic Sections). This changes the tracking granularity only: every source topic remains attached to exactly one study chapter, and no syllabus content has been added or removed.

## Updating `assets/syllabus.json`

The syllabus is bundled offline at `app/src/main/assets/syllabus.json` and parsed at runtime by `SyllabusAssetLoader`:

```json
{
  "examName": "JEE (Main) 2027 - Paper 1 (B.E./B.Tech.)",
  "syllabusYear": 2027,
  "sourceName": "National Testing Agency (NTA)",
  "sourceUrl": "https://jeemain.nta.nic.in/syllabus/",
  "bulletinUrl": "...",
  "fetchedDate": "2026-11-24",
  "session1ExamStartDate": "2027-01-20",
  "session1ExamDatesNote": "...",
  "subjects": [
    {
      "id": "physics | chemistry | maths",
      "name": "Physics | Chemistry | Maths",
      "branches": [
        {
          "id": "branch_id",
          "name": "Physical | Organic | Inorganic | All Units",
          "chapters": [
            {
              "id": "stable_study_chapter_id",
              "sourceUnitId": "original_nta_unit_id",
              "sourceUnitName": "Official NTA Unit Name",
              "unitNumber": 1,
              "partNumber": 1,
              "partCount": 2,
              "name": "Study Chapter Name",
              "topics": ["Topic 1", "Topic 2"]
            }
          ]
        }
      ]
    }
  ]
}
```

### Guidelines when editing `syllabus.json`
1. Keep each study chapter's `"id"` stable after release. Split chapters use child IDs and retain the old NTA unit ID in `"sourceUnitId"`; existing Room progress is inherited by each child until that child gets its own record.
2. Keep `"sourceUnitId"`, `"sourceUnitName"`, `"unitNumber"`, `"partNumber"`, and `"partCount"` so each study chapter remains traceable to the official NTA unit.
3. For Chemistry, preserve the three branch objects (`"physical"`, `"organic"`, `"inorganic"`) so the 3-tab Chemistry screen stays populated.
4. Keep every source topic exactly once across the child chapters; do not add topics beyond the official syllabus.
5. Update `"syllabusYear"`, `"sourceUrl"`, and `"fetchedDate"` whenever NTA publishes a newer syllabus revision.
