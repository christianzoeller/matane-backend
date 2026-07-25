package christianzoeller.dev.matane.backend.integration

import christianzoeller.dev.matane.backend.model.domain.Radical
import christianzoeller.dev.matane.backend.repository.RadicalImportRepository
import christianzoeller.dev.matane.backend.repository.RadicalImportRepositoryImpl
import christianzoeller.dev.matane.backend.repository.RadicalRepository
import christianzoeller.dev.matane.backend.repository.RadicalRepositoryImpl
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import java.io.InputStream
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RadicalImportTests {
    private fun makeRadicalRepository(): RadicalRepository {
        return RadicalRepositoryImpl()
    }

    private fun makeRadicalImportRepository(): RadicalImportRepository {
        return RadicalImportRepositoryImpl()
    }

    @ParameterizedTest
    @MethodSource("getKradfileRadkfileAndResultCombinations")
    fun `radicals and kanji are correctly parsed from KRADFILE AND RADKFILE`(
        radkfileRadicalSection: String,
        expectedRadical: Radical
    ) = runTest {
        val radicalRepository = makeRadicalRepository()
        val radicalImportRepository = makeRadicalImportRepository()

        // For the moment, we are only parsing the KRADFILE to replace kanji
        // used as substitute for a radical with the actual radical.
        val kradfile = makeKradfileForKanjiLine("")
        val radkfile = makeRadkfileForRadicalSection(radkfileRadicalSection)
        val kradFileParsingResult = radicalImportRepository.importFromKradfile(kradfile)
        val radkfileParsingResult = radicalImportRepository.importFromRadkfile(radkfile)
        val lookupResult = radicalRepository.getRadicalByLiteral(expectedRadical.literal)
        val actualRadical = lookupResult.getOrNull()

        assertTrue(kradFileParsingResult.isSuccess)
        assertTrue(radkfileParsingResult.isSuccess)
        assertTrue(lookupResult.isSuccess)
        assertNotNull(actualRadical)
        assertEquals(
            expected = expectedRadical,
            actual = actualRadical
        )
    }

    @ParameterizedTest
    @MethodSource("getInvalidRadkfileSections")
    fun `invalid RADKFILE sections are rejected`(
        radkfileRadicalSection: String,
        radicalLiteral: String
    ) = runTest {
        val radicalRepository = makeRadicalRepository()
        val radicalImportRepository = makeRadicalImportRepository()

        // For the moment, we are only parsing the KRADFILE to replace kanji
        // used as substitute for a radical with the actual radical.
        val kradfile = makeKradfileForKanjiLine("")
        val radkfile = makeRadkfileForRadicalSection(radkfileRadicalSection)
        val kradFileParsingResult = radicalImportRepository.importFromKradfile(kradfile)
        val radkfileParsingResult = radicalImportRepository.importFromRadkfile(radkfile)
        val lookupResult = radicalRepository.getRadicalByLiteral(radicalLiteral)
        val radical = lookupResult.getOrThrow()

        assertTrue(kradFileParsingResult.isSuccess)
        assertTrue(radkfileParsingResult.isFailure)
        assertTrue(lookupResult.isSuccess)
        assertNull(radical)
    }

    private fun makeKradfileForKanjiLine(
        kanjiLine: String
    ): InputStream {
        val fileContent = kradfileStart.plus("\n$kanjiLine")
        return fileContent.byteInputStream()
    }

    private fun makeRadkfileForRadicalSection(
        radicalSection: String
    ): InputStream {
        val fileContent = radkfileStart.plus("\n$radicalSection")
        return fileContent.byteInputStream()
    }

    companion object {
        @JvmStatic
        private fun getKradfileRadkfileAndResultCombinations(): List<Arguments> {
            return listOf(
                Arguments.argumentSet(
                    "minimal example",
                    minimalRadkfileContent,
                    minimalRadical
                ),
                Arguments.argumentSet(
                    "replacement needed",
                    replacementNeededRadkfileContent,
                    replacementNeededRadical
                )
            )
        }

        @JvmStatic
        private fun getInvalidRadkfileSections(): List<Arguments> {
            return listOf(
                Arguments.argumentSet(
                    "missing stroke count",
                    missingStrokeCountRadkfileContent,
                    "也"
                ),
                Arguments.argumentSet(
                    "missing new radical indicator",
                    missingNewRadicalIndicatorRadkfileContent,
                    "曰"
                ),
                Arguments.argumentSet(
                    "missing kanji",
                    missingKanjiRadkfileContent,
                    "毛"
                )
            )
        }

        // region Valid input
        private val minimalRadkfileContent = """
            $ 气 4
            気汽愾气氛氤氣
        """.trimIndent()

        private val minimalRadical = Radical(
            literal = "气",
            strokeCount = 4,
            numberOfKanji = 7,
            kanjiWithStrokeCounts = mapOf(
                "気" to 6,
                "汽" to 7,
                "愾" to 13,
                "气" to 4,
                "氛" to 8,
                "氤" to 10,
                "氣" to 10
            )
        )

        private val replacementNeededRadkfileContent = """
            $ 邦 3 kozatoR
            郁廓郭郷
            響饗郡祁
        """.trimIndent()

        private val replacementNeededRadical = Radical(
            literal = "⻏",
            strokeCount = 3,
            numberOfKanji = 8,
            kanjiWithStrokeCounts = mapOf(
                "郁" to 9,
                "廓" to 14,
                "郭" to 11,
                "郷" to 11,
                "響" to 20,
                "饗" to 22,
                "郡" to 10,
                "祁" to 7
            )
        )
        // endregion

        // region Invalid input
        private val missingStrokeCountRadkfileContent = """
            $ 也
            匜咃她彵拖揓杝柂椸沲牠竾絁虵袘訑貤迆迤酏鉇阤陁駞
        """.trimIndent()
        // endregion

        private val missingNewRadicalIndicatorRadkfileContent = """
            曰 4
            亯倝偒傹傽凕勆匫噆墇嫽嵑嶛幜廜廥戠揎撦斮旵旾旿昍昒昖昝昣昦昩昹昷晀晆晊晘
            晵晿晹晼暚暛暜暟曂曃曌曎曔曫曮朇柦椱楦殟涽溍溻澓焸煋煚狟猲獠瑨璮畼睗碏磳
            箺篂緄緆緍翨蔇蟙蟺蠞誯誻貋賯趞趠踷躢逿遢郒鄍鄶鈤鍺鐕鐟鐯鑙陼韅飦飶餇餟餴
            餹饇饙饛馛馝馟驔鬄鬺鯹鰑鰨鰽鶕鶗麘齃齄
        """.trimIndent()

        private val missingKanjiRadkfileContent = """
            $ 毛 4
            
        """.trimIndent()
    }
}

private const val kradfileStart = """#
#                           K R A D F I L E
#
#	Copyright 2001/2007 Michael Raine, James Breen and the Electronic
#       Dictionary Research & Development Group 
#	See: http://www.edrdg.org/edrdg/licence.html
#       for permissions for use and redistribution.
# 
# This is the data file from which the "radkfile" is made, which in turn
# drives the multi-radical lookup method in XJDIC, WWWJDIC and possibly 
# other dictionary and related software.
# 
# The file is based on work done in 1994/1995 by Michael Raine in which he
# analyzed all the JIS1/2 kanji and identified the constituent radicals and 
# other common elements, with the intention of facilitating the selection of
# kanji within a dictionary program by identifying multiple elements.
# The file was revised by Jim Breen in September 1995. Further revisions were
# done in 1998/9 at the suggestion of Wolfgang Conrath, then a revision was
# carried out in 2001 using suggestions from Yutaka Ohno based on a similar
# decomposition made by Kobayashi. Further amendments were made in July
# 2001 after suggestions from Hendrik.
#
# The file has been updated on numerous occasions since then.
# 
# The file consists of 6,355 lines of text; one for each of the 
# JIS X 0208-1997 kanji. Each line is a follows:
# - the kanji itself,
# - a space followed by a colon (:) followed by a space,
# - one or more radicals/elements which can be seen in the kanji. These
#   are drawn from JIS X 0208-1997. Where the element alone is not in
#   JIS X 0208, a kanji which contains the element is used instead.
#
# The decomposition is based on what can be seen in typical kanji
# glyphs. Elements themselves can be further subdivided. For example,
# 舌 is an element and so is 口, so the elements in 話 are <口 舌 言>.
# 
# The elements used have been drawn from JIS X 0208. As this codeset
# does not contain the exact elements, characters have been chosen
# which contain the element. For example, 艾 is used for the kusa-kanmuri
# element at the top, and 邦 is used for the kozato element on the right.
#
# The mappings of the characters used to the characters in the Unicode,
# mostly in the, "CJK Radicals Supplement" and "KangXi Radicals", are below.
#
# 化 U+2E85
# 个 U+201A2
# 并 U+4E37
# 刈 U+2E89
# 込 U+2ECC
# 尚 U+2E8C
# 忙 U+2E96
# 扎 U+2E98
# 汁 U+2EA1
# 犯 U+2EA8
# 艾 U+2EBE
# 邦 U+2ECF
# 阡 U+2ED6
# 老 U+2EB9
# 杰 U+2EA3
# 礼 U+2EAD
# 疔 U+2F67
# 禹 U+2F71
# 初 U+2EC2
# 買 U+2EB2
# 滴 U+5547
# 乞 U+20089
# 
# Jim Breen, Tokyo, January 2001
#            Melbourne, July 2001
#            Melbourne, Dec  2004
#            Melbourne, Oct  2013
#            Melbourne, Mar  2023
#
####### CHANGES (some of them) ############################
# Nov 2004 - 八 replaced by ハ and 并
# Aug 2005 - added 斉; replaced 薺 with 齊
# Jan 2006 - added 一 to 今
# Apr 2006 - changed 坐, 座 and 挫 from 入 to 人
# Aug 2006 - added 卩 to 危 and 卵, dropped 刈 from 唖
# Sep 2006 - added 刀 and 氏 to 齊 and derivatives
# Nov 2006 - added 巛 as an indexer, replacing 川 for many kanji
# Jan 2007 - revised 春榛奏泰椿俸奉捧棒湊輳 adding 人 and removing ノ
# Sep 2007 - made sure all the 糸 indices also had 幺 and 小
# Apr 2008 - added 廾 to all cases of 齊
# Dec 2008 - added ハ to 詮,粉; 一 and ｜ to 置; ｜ and 丶 to 否
# Jun 2013 - added 尸 to 岷愍民氓泯眠緡罠
# Jun 2013 - added 大 to 春規泰椿榛秦規頬麩
# Jun 2013 - changed 除 to use 示, as with 余
# Jun 2013 - added 人 to 乞飾傷乾塩復悔腹臨
# Jun 2013 - added 糸 to 衆, 刀 to 班, 勹 to 詭
# Oct 2013 - repaired a lot of 風 cases to include 几 and 虫 (Matthew Heyse)
# Mar 2014 - added 鬯 to 鬱 (Dmitri Gribenko)
# May 2014 - added 勹 to 捌 and 別 (via Kim Ahlström)
# Jun 2014 - added to 金 (王 ハ 个 并)
# Jun 2014 - added 杰 to all of the 馬-containing kanji and two of the 鳥 kanji
# Aug 2014 - a major set of updates triggered by Ben Bullock's feedback. See
#            http://www.lemoda.net/japanese/kradfix/index.html
#            and the discussion on the edict-jmdict@yahoogroups.com list
# Feb 2015 - adding another shape, as in the top of 乞.
# Jun 2015 - added 乞 to 179 kanji as suggested by Ben Bullock
# Aug 2020 - changed 夂 to 攵 for 徽, 務 and 霧
# Jul 2021 - added 月 to 癇
# Oct 2021 - removed 邑 from 悒 - wasn't on our list.
# Apr 2022 - add 凵 to kanji containing 出.
# May 2022 - 爿 and 片 added to 淵
# Jun 2022 - made sure the 夫 pattern is indexed by 二 + 人 and 亠 + 大
# May 2023 - changed 廃 to have 二 instead of 一
###########################################################
"""

private const val radkfileStart = """#
#                           R A D K F I L E
#
#	Copyright 2001/2007 Michael Raine, James Breen and the Electronic
#       Dictionary Research & Development Group
#	See: http://www.edrdg.org/edrdg/licence.html
#       for permissions for use and redistribution.
# 
# This is the data file that drives the multi-radical lookup method in XJDIC,
# WWWJDIC and possibly other dictionary and related software.
# 
# The file is based on work done in 1994/1995 by Michael Raine in which he
# analyzed all the JIS1/2 kanji and identified the constituent radicals and 
# other common elements, with the intention of facilitating the selection of
# kanji within a dictionary program by identifying multiple elements.
# The file was revised by Jim Breen in September 1995. Further revisions were
# done in 1998/9 at the suggestion of Wolfgang Conrath, then a revision was
# carried out in 2001 using suggestions from Yutaka Ohno based on a similar
# decomposition made by Kobayashi. Further amendments were made in July
# 2001 after suggestions from Hendrik.
#
# The file has been modified on numerous occasions. See the header on the
# "kradfile" for some details of these.
# 
# The format of the file is as follows:
# 
# (a) all lines starting with a # are comments
# (b) all lines starting with a $ identify a kanji element, followed by its
# stroke-count and optionally either the JIS X 0212 code of the kanji 
# whose glyph better depicts the element in question or the name of an image
# file (used by the WWWJDIC server).
# (c) all other lines with kanji in them are associated with the previously
# identified element.
# 
# The file can, of course, be modified by users to suit their preferences.
# Note that this file has been automatically compiled from another file,
# "kradfile", in which each of the JIS1/2 kanji is listed, along with its
# elements.
# 
# Jim Breen, Tokyo, January 2001
#            Melbourne, July 2001
#            Melbourne, Dec  2004
#            Melbourne, Oct  2013
#
"""
