package ec.y2025

import ec.Answer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class Quest09Test {

    private val quest = Quest09()

    @Test
    fun `part 1 sample`() {
        val sample = """
            1:CAAGCGCTAAGTTCGCTGGATGTGTGCCCGCG
            2:CTTGAATTGGGCCGTTTACCTGGTTTAACCAT
            3:CTAGCGCTGAGCTGGCTGCCTGGTTGACCGCG
        """.trimIndent()
        assertEquals(Answer(414), quest.part1(sample))
    }

    @Test
    fun `the child is found wherever it is listed`() {
        val sample = """
            3:CTAGCGCTGAGCTGGCTGCCTGGTTGACCGCG
            1:CAAGCGCTAAGTTCGCTGGATGTGTGCCCGCG
            2:CTTGAATTGGGCCGTTTACCTGGTTTAACCAT
        """.trimIndent()
        assertEquals(Answer(414), quest.part1(sample))
    }

    @Test
    fun `notes that break the rules are rejected, not counted`() {
        assertFailsWith<IllegalArgumentException> { quest.part1("1:ACGX\n2:ACGT\n3:ACGT") }
        assertFailsWith<IllegalArgumentException> { quest.part1("1:ACG\n2:ACGT\n3:ACGT") }
        assertFailsWith<IllegalArgumentException> { quest.part1("1:ACGT\n1:ACGT\n3:ACGT") }
        assertFailsWith<NoSuchElementException> { quest.part1("1:A\n2:C\n3:G") }
    }

    @Test
    fun `part 2 sample`() {
        val sample = """
            1:GCAGGCGAGTATGATACCCGGCTAGCCACCCC
            2:TCTCGCGAGGATATTACTGGGCCAGACCCCCC
            3:GGTGGAACATTCGAAAGTTGCATAGGGTGGTG
            4:GCTCGCGAGTATATTACCGAACCAGCCCCTCA
            5:GCAGCTTAGTATGACCGCCAAATCGCGACTCA
            6:AGTGGAACCTTGGATAGTCTCATATAGCGGCA
            7:GGCGTAATAATCGGATGCTGCAGAGGCTGCTG
        """.trimIndent()
        assertEquals(Answer(1245), quest.part2(sample))
    }

    @Test
    fun `a child that fits two pairs of parents is rejected, not counted`() {
        assertFailsWith<IllegalArgumentException> { quest.part2("1:ACGT\n2:ACGT\n3:ACGT\n4:ACGT") }
    }

    @Test
    fun `part 3 samples`() {
        val sample = """
            1:GCAGGCGAGTATGATACCCGGCTAGCCACCCC
            2:TCTCGCGAGGATATTACTGGGCCAGACCCCCC
            3:GGTGGAACATTCGAAAGTTGCATAGGGTGGTG
            4:GCTCGCGAGTATATTACCGAACCAGCCCCTCA
            5:GCAGCTTAGTATGACCGCCAAATCGCGACTCA
            6:AGTGGAACCTTGGATAGTCTCATATAGCGGCA
            7:GGCGTAATAATCGGATGCTGCAGAGGCTGCTG
        """.trimIndent()
        assertEquals(Answer(12), quest.part3(sample))

        val joined = sample + "\n8:GGCGTAAAGTATGGATGCTGGCTAGGCACCCG"
        assertEquals(Answer(36), quest.part3(joined))
    }

    @Test
    fun `two biggest families of the same size are rejected, not guessed between`() {
        val tied = "1:AA\n2:CC\n3:AC\n4:GG\n5:TT\n6:GT"
        assertFailsWith<IllegalArgumentException> { quest.part3(tied) }
    }
}
