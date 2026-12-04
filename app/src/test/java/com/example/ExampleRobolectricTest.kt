package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SyllabusAssetLoader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `app name and granular JEE Main 2027 syllabus load correctly`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("JEE Tracker", appName)

    val syllabus = SyllabusAssetLoader(context).loadSyllabus()
    assertEquals(2027, syllabus.syllabusYear)
    assertEquals(3, syllabus.subjects.size)

    val physics = syllabus.subjects.first { it.id == "physics" }.branches.flatMap { it.chapters }
    val chemistry = syllabus.subjects.first { it.id == "chemistry" }.branches.flatMap { it.chapters }
    val maths = syllabus.subjects.first { it.id == "maths" }.branches.flatMap { it.chapters }
    val all = physics + chemistry + maths

    // Chapter-level tracking expands the 54 official NTA units without dropping topics.
    assertEquals(33, physics.size)
    assertEquals(31, chemistry.size)
    assertEquals(26, maths.size)
    assertEquals(90, all.size)

    // Every official NTA unit remains traceable from the smaller study chapters.
    assertEquals(20, physics.map { it.sourceUnitId }.distinct().size)
    assertEquals(20, chemistry.map { it.sourceUnitId }.distinct().size)
    assertEquals(14, maths.map { it.sourceUnitId }.distinct().size)
    assertEquals(20, physics.map { it.unitNumber }.distinct().size)
    assertEquals(20, chemistry.map { it.unitNumber }.distinct().size)
    assertEquals(14, maths.map { it.unitNumber }.distinct().size)

    // Legacy progress remains associated with the original NTA unit for split chapters.
    assertTrue(physics.any { it.id == "phy_02_part1" && it.sourceUnitId == "phy_02" })
    assertTrue(physics.any { it.id == "phy_02_part2" && it.sourceUnitId == "phy_02" })
    assertEquals(2, physics.count { it.sourceUnitId == "phy_02" })

    assertEquals(all.size, all.map { it.id }.distinct().size)
    assertTrue(all.all { it.topics.isNotEmpty() && it.sourceUnitName.isNotBlank() })
    assertEquals("3 Q/shift", physics.first { it.id == "phy_16_part1" }.weightageTag)
    assertTrue(chemistry.first { it.id == "chem_12" }.isImportant)
    assertEquals("3-4 Q/shift", maths.first { it.id == "math_10_part1" }.weightageTag)
  }
}
