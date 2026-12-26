package com.example

import com.example.game.School
import com.example.game.SpellCatalog
import com.example.game.SpellSchool
import com.example.game.SoloEncounterCatalog
import com.example.game.WizardProfile
import com.example.ui.screens.floatingCombatResultText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpellProgressionTest {
    @Test
    fun `each school gets eight additional spells across unlock levels`() {
        assertEquals(60, SpellCatalog.allSpells.size)
        assertEquals(SpellCatalog.allSpells.size, SpellCatalog.allSpells.map { it.id }.toSet().size)
        School.entries.forEach { school ->
            val schoolSpells = SpellCatalog.allSpells.filter { it.school == SpellSchool.valueOf(school.name) }
            assertEquals(14, schoolSpells.size)
            assertEquals(8, schoolSpells.count { it.unlockLevel > 1 })
        }
    }

    @Test
    fun `new spells unlock at successive wizard levels`() {
        (2..9).forEach { level ->
            val (unlockLevel, spells) = SpellCatalog.nextUnlocks(level - 1)
                ?: error("Expected a card unlock at level $level")
            assertEquals(level, unlockLevel)
            assertEquals(4, spells.size)
            assertTrue(spells.all { SpellCatalog.isUnlocked(it, level) })
            assertFalse(spells.any { SpellCatalog.isUnlocked(it, level - 1) })
        }
        assertEquals(null, SpellCatalog.nextUnlocks(9))
    }

    @Test
    fun `cast text resolves the exact spell for its arena effect`() {
        assertEquals("Volcanic Eruption", SpellCatalog.findMentionedSpell("Cinder cast Volcanic Eruption → 340 DMG!")?.name)
        assertEquals("Unicorn's Grace", SpellCatalog.findMentionedSpell("Wizard cast Unicorn's Grace (+390 HP)")?.name)
        assertEquals(null, SpellCatalog.findMentionedSpell("The duel circle ignites!"))
    }

    @Test
    fun `combat result text formats damage and healing values`() {
        assertEquals("-340", floatingCombatResultText("Cinder cast Volcanic Eruption -> 340 DMG!", "DAMAGE"))
        assertEquals("+390", floatingCombatResultText("Wizard cast Unicorn's Grace (+390 HP)", "HEAL"))
        assertEquals(null, floatingCombatResultText("Wizard gained a shield", "BUFF"))
        assertEquals(null, floatingCombatResultText("Cinder cast Volcanic Eruption", "DAMAGE"))
    }

    @Test
    fun `profile level progresses every 150 xp`() {
        assertEquals(1, WizardProfile(xp = 149L).level)
        assertEquals(2, WizardProfile(xp = 150L).level)
        assertEquals(3, WizardProfile(xp = 300L).level)
    }

    @Test
    fun `solo gauntlet unlocks larger monster groups at progression levels`() {
        val encounters = SoloEncounterCatalog.encounters
        assertEquals(listOf(1, 2, 3, 4), encounters.map { it.enemies.size })
        assertEquals(listOf(1, 3, 6, 9), encounters.map { it.requiredLevel })
        encounters.forEach { encounter ->
            assertEquals(encounter.enemies.size, encounter.enemies.map { it.id }.toSet().size)
            assertTrue(encounter.enemies.all { enemy ->
                enemy.maxHp > 0 &&
                    enemy.deckIds.isNotEmpty() &&
                    enemy.deckIds.all { SpellCatalog.findById(it) != null }
            })
            assertTrue(SoloEncounterCatalog.isUnlocked(encounter, encounter.requiredLevel))
            assertFalse(SoloEncounterCatalog.isUnlocked(encounter, encounter.requiredLevel - 1))
        }
    }

    @Test
    fun `default decks only contain level one cards`() {
        School.entries.forEach { school ->
            assertTrue(
                SpellCatalog.defaultDeckFor(school).all { cardId ->
                    SpellCatalog.findById(cardId)?.let { it.unlockLevel == 1 } == true
                }
            )
        }
    }
}
