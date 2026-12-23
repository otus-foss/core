package com.otusfoss.core.designsystem.mail.read.html

import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import com.otusfoss.core.designsystem.theme.tokens.content.ReadTokens

/**
 * The style of the placeholders of images shown from the device: a box on the theme's raised
 * surface with its mark over the words that say why the image is missing, in the theme's colors
 * whatever the page's, so they read on a designed mail's white page too. A [ImagePlaceholder.Queued]
 * one has a dotted border and an hourglass, a [ImagePlaceholder.Failed] one a solid border and an
 * error mark. Words that do not fit a small image's box are cut off, and a tiny one keeps only its
 * border; screen readers still get the words.
 */
internal fun localPlaceholderStyle(
    palette: OtusPalette,
    key: RenderKey,
): String {
    val queued = ".${key.className(ImagePlaceholder.Queued.className)}"
    val failed = ".${key.className(ImagePlaceholder.Failed.className)}"
    val line = palette.text3.css()
    val mark = palette.text2.css()
    val border = ReadTokens.placeholderBorder.css()
    val icon = ReadTokens.placeholderIcon.css()
    return cssRule(
        "$queued,$failed",
        "display:inline-flex",
        "flex-direction:column",
        "align-items:center",
        "justify-content:center",
        "gap:${ReadTokens.placeholderGap.css()}",
        "padding:${ReadTokens.placeholderGap.css()}",
        "box-sizing:border-box",
        "max-width:100%",
        "overflow:hidden",
        "vertical-align:middle",
        "border-radius:${ReadTokens.placeholderRadius.css()}",
        "background:${palette.bgLight.css()}",
        "color:${palette.text2.css()}",
        "font-size:${ReadTokens.placeholderTextSize.css()}",
        "line-height:1.3",
        "text-align:center",
        "text-decoration:none",
    ) +
        cssRule(queued, "border:$border dotted $line") +
        cssRule(failed, "border:$border solid $line") +
        cssRule("$queued::before,$failed::before", "content:\"\"", "flex:none", "width:$icon", "height:$icon") +
        cssRule(
            "$queued::before",
            "background:url(\"${markUri(HOURGLASS_SHADE, HOURGLASS_LINE, mark)}\") center/$icon no-repeat",
        ) +
        cssRule(
            "$failed::before",
            "background:url(\"${markUri(ERROR_SHADE, ERROR_LINE, mark)}\") center/$icon no-repeat",
        ) +
        // A tiny image's placeholder keeps only its border, as its mark and words would not fit.
        cssRule(".${key.className(TINY)}", "padding:0") +
        cssRule(".${key.className(TINY)}::before", "display:none")
}

/** A two-tone symbol of Otus's 24-unit grid as an SVG data address, its [shade] lighter than its [line]. */
private fun markUri(
    shade: String,
    line: String,
    color: String,
): String {
    val fill = color.replace("#", "%23")
    val svg =
        "%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E" +
            "%3Cpath fill='$fill' fill-opacity='0.45' fill-rule='evenodd' d='$shade'/%3E" +
            "%3Cpath fill='$fill' fill-rule='evenodd' d='$line'/%3E%3C/svg%3E"
    return "data:image/svg+xml," + svg.replace(" ", "%20")
}

// The paths of the symbols symbol_hourglass_empty and symbol_error, which tools/symbols draws.

private const val HOURGLASS_SHADE =
    "M16.249 17.088C16.378 17.069 16.503 17.030 16.616 16.964C17.102 16.681 17.264 16.035 16.964 " +
        "15.559C16.798 15.295 16.544 15.084 16.331 14.859C15.921 14.425 15.513 13.987 15.093 13.561C14.887 13.353 " +
        "14.663 13.139 14.502 12.892C14.324 12.620 14.226 12.289 14.235 11.963C14.242 11.651 14.344 11.345 14.516 " +
        "11.087C14.698 10.814 14.953 10.584 15.181 10.349C15.575 9.945 15.960 9.531 16.349 9.122C16.681 8.773 " +
        "17.117 8.435 17.118 7.908C17.119 7.795 17.098 7.680 17.061 7.573C17.029 7.480 16.983 7.393 16.925 " +
        "7.314C16.768 7.100 16.533 6.960 16.272 6.916C16.109 6.888 15.941 6.896 15.776 6.896C15.543 6.896 15.310 " +
        "6.896 15.076 6.896C13.425 6.896 11.775 6.896 10.124 6.896C9.607 6.896 9.090 6.896 8.573 6.896C8.281 " +
        "6.896 7.966 6.863 7.679 6.925C7.551 6.952 7.430 7.003 7.322 7.076C6.871 7.382 6.751 8.008 7.050 " +
        "8.462C7.222 8.723 7.473 8.933 7.686 9.159C8.083 9.583 8.482 10.008 8.890 10.421C9.096 10.630 9.321 " +
        "10.843 9.484 11.087C9.665 11.359 9.770 11.685 9.766 12.012C9.762 12.323 9.667 12.633 9.498 12.893C9.309 " +
        "13.182 9.040 13.422 8.801 13.668C8.421 14.062 8.045 14.461 7.668 14.860C7.338 15.209 6.895 15.545 6.881 " +
        "16.067C6.878 16.181 6.896 16.296 6.931 16.404C6.961 16.498 7.005 16.586 7.061 16.666C7.213 16.884 7.443 " +
        "17.031 7.703 17.081C7.882 17.114 8.068 17.104 8.249 17.104C8.482 17.104 8.715 17.104 8.949 17.104C10.566 " +
        "17.104 12.184 17.104 13.801 17.104C14.318 17.104 14.835 17.104 15.352 17.104C15.646 17.104 15.957 17.132 " +
        "16.249 17.088Z"

private const val HOURGLASS_LINE =
    "M17.916 5.382C18.128 5.355 18.331 5.287 18.518 5.184C18.706 5.081 18.874 4.943 19.011 4.777C19.546 4.125 " +
        "19.512 3.138 18.927 2.527C18.792 2.386 18.628 2.265 18.452 2.178C18.039 1.974 17.591 2.000 17.143 " +
        "2.000C16.525 2.000 15.908 2.000 15.291 2.000C12.922 2.000 10.552 2.000 8.183 2.000C7.749 2.000 7.316 " +
        "2.000 6.882 2.000C6.618 2.000 6.347 1.982 6.085 2.017C5.677 2.071 5.293 2.272 5.022 2.582C4.466 3.221 " +
        "4.474 4.203 5.038 4.834C5.182 4.994 5.355 5.124 5.547 5.220C5.722 5.307 5.914 5.363 6.109 5.385C6.355 " +
        "5.412 6.610 5.396 6.857 5.396C7.308 5.396 7.758 5.396 8.209 5.396C9.560 5.396 10.912 5.396 12.263 " +
        "5.396C13.498 5.396 14.732 5.396 15.967 5.396C16.367 5.396 16.768 5.396 17.168 5.396C17.415 5.396 17.670 " +
        "5.413 17.916 5.382ZM17.895 21.986C18.105 21.960 18.314 21.897 18.500 21.797C19.246 21.397 19.587 20.475 " +
        "19.281 19.685C19.211 19.502 19.105 19.329 18.976 19.182C18.823 19.008 18.635 18.869 18.426 18.769C18.025 " +
        "18.577 17.596 18.604 17.164 18.604C16.530 18.604 15.896 18.604 15.262 18.604C12.909 18.604 10.557 18.604 " +
        "8.204 18.604C7.754 18.604 7.303 18.604 6.853 18.604C6.590 18.604 6.317 18.584 6.056 18.622C5.648 18.682 " +
        "5.268 18.891 5.003 19.207C4.867 19.370 4.759 19.561 4.692 19.763C4.635 19.934 4.606 20.113 4.606 " +
        "20.294C4.602 21.164 5.274 21.901 6.138 21.990C6.401 22.017 6.672 22.000 6.937 22.000C7.387 22.000 7.837 " +
        "22.000 8.288 22.000C9.656 22.000 11.024 22.000 12.392 22.000C13.594 22.000 14.795 22.000 15.996 " +
        "22.000C16.397 22.000 16.797 22.000 17.197 22.000C17.428 22.000 17.665 22.014 17.895 21.986Z"

private const val ERROR_SHADE =
    "M12.458 21.990C12.917 21.962 13.372 21.917 13.824 21.832C14.840 21.643 15.819 21.293 16.731 " +
        "20.809C17.792 20.245 18.754 19.475 19.540 18.567C20.262 17.731 20.848 16.786 21.265 15.763C21.789 14.480 " +
        "22.051 13.063 21.997 11.678C21.926 9.836 21.360 8.038 20.349 6.495C19.743 5.570 18.971 4.754 18.099 " +
        "4.076C17.231 3.403 16.240 2.876 15.199 2.528C14.053 2.145 12.825 1.945 11.616 2.006C10.133 2.080 8.699 " +
        "2.453 7.379 3.134C6.311 3.683 5.338 4.441 4.541 5.340C3.874 6.093 3.319 6.937 2.901 7.853C2.268 9.236 " +
        "1.955 10.777 2.002 12.298C2.059 14.136 2.634 15.945 3.637 17.484C4.232 18.397 4.988 19.205 5.843 " +
        "19.878C6.734 20.580 7.750 21.120 8.825 21.480C9.985 21.868 11.235 22.062 12.458 21.990Z"

private const val ERROR_LINE =
    "M12.145 13.091C12.307 13.074 12.467 13.034 12.618 12.971C13.111 12.766 13.465 12.318 13.568 " +
        "11.796C13.635 11.458 13.604 11.097 13.604 10.754C13.604 10.287 13.604 9.820 13.604 9.353C13.604 9.003 " +
        "13.604 8.653 13.604 8.303C13.604 8.020 13.604 7.736 13.604 7.453C13.604 7.138 13.604 6.827 13.491 " +
        "6.528C13.243 5.872 12.552 5.442 11.854 5.510C11.208 5.572 10.639 6.036 10.465 6.664C10.398 6.905 10.396 " +
        "7.150 10.396 7.399C10.396 7.599 10.396 7.799 10.396 7.999C10.396 8.766 10.396 9.533 10.396 10.300C10.396 " +
        "10.583 10.396 10.867 10.396 11.150C10.396 11.467 10.397 11.775 10.512 12.074C10.761 12.726 11.446 13.162 " +
        "12.145 13.091ZM12.187 18.487C12.433 18.460 12.668 18.384 12.883 18.263C13.098 18.142 13.290 17.974 " +
        "13.439 17.777C14.026 17.003 13.855 15.853 13.086 15.268C12.916 15.139 12.722 15.040 12.518 14.979C12.298 " +
        "14.914 12.067 14.887 11.838 14.910C11.576 14.936 11.324 15.016 11.096 15.148C10.896 15.263 10.719 15.419 " +
        "10.578 15.602C10.439 15.784 10.333 15.993 10.271 16.213C10.000 17.170 10.592 18.190 11.552 18.439C11.759 " +
        "18.493 11.974 18.510 12.187 18.487Z"
