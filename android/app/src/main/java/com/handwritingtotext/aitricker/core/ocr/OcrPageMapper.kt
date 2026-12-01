package com.handwritingtotext.aitricker.core.ocr

/**
 * One recognised element (ML Kit calls it a word) with the pixel box the model reported, or
 * null when it reported none. Plain data, so a page can be described in a unit test without
 * building ML Kit objects.
 */
data class RecognizedElement(val text: String, val box: TextBox? = null)

/** One recognised line: its text, its box and the elements it is made of. */
data class RecognizedLine(
    val text: String,
    val box: TextBox? = null,
    val elements: List<RecognizedElement> = emptyList(),
)

/** One recognised block. Kept because ML Kit groups lines into blocks. */
data class RecognizedBlock(val lines: List<RecognizedLine>)

/** A pixel box in the upright image. */
data class TextBox(val left: Int, val top: Int, val right: Int, val bottom: Int)

/**
 * The last step between the recogniser and the rest of the app: ML Kit's `Text`, `TextBlock`,
 * `Line` and `Element` turned into [OcrPage] and [OcrWord].
 *
 * It is a pure function over [RecognizedBlock]s, so the test fakes feed it plain elements and
 * the real engine only has to copy the ML Kit objects' fields across. A line or element with
 * no box becomes a zero-sized box at (0, 0) — the merger already treats that as "no geometry"
 * and refuses to place such a word by position.
 */
object OcrPageMapper {

    /** The page for these blocks; a null list (nothing recognised) is an empty page. */
    fun toPage(blocks: List<RecognizedBlock>?): OcrPage =
        OcrPage(
            lines = blocks.orEmpty().flatMapIndexed { blockIndex, block ->
                block.lines.map { line ->
                    OcrLine(
                        text = line.text,
                        block = blockIndex,
                        top = line.box?.top ?: 0,
                        left = line.box?.left ?: 0,
                        bottom = line.box?.bottom ?: 0,
                        right = line.box?.right ?: 0,
                        // Word boxes let a mostly-Hindi line be completed with the English
                        // words only the Latin model could read.
                        words = line.elements.map { element ->
                            OcrWord(
                                text = element.text,
                                left = element.box?.left ?: 0,
                                right = element.box?.right ?: 0,
                            )
                        },
                    )
                }
            },
        )
}
