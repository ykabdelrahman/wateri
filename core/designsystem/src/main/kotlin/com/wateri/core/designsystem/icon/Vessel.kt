package com.wateri.core.designsystem.icon

import androidx.compose.ui.graphics.vector.PathParser

/** Reusable glassware. Coordinates share a 48 unit canvas with the garnishes in [DrinkPainter]. */
internal enum class Vessel(bodyData: String, drinkData: String, trimData: String, reflectionData: String) {
    Glass(
        "M7 8H41L36 40Q36 44 31 44H17Q12 44 12 40Z",
        "M5 20Q13 15 24 20T43 18V46H6Z",
        "M7 8H41",
        "M14 15L17 32",
    ),
    Tumbler(
        "M6 14H42L39 39Q39 43 34 43H14Q9 43 9 39Z",
        "M5 21Q13 24 24 21T43 22V39H6Z",
        "M10 38H38",
        "M13 19L14 29",
    ),
    Shot(
        "M10 11H38L34 39Q34 43 30 43H18Q14 43 14 39Z",
        "M9 18Q17 15 24 18T39 18V36H9Z",
        "M15 36H33",
        "M16 16L18 28",
    ),
    Bottle(
        "M17 9H31V14Q37 16 37 21V40Q37 44 32 44H16Q11 44 11 40V21Q11 16 17 14Z",
        "M9 23Q15 19 24 22T42 20V47H8Z",
        "M12 27H36M12 36H36",
        "M16 22V32",
    ),
    Sports(
        "M11 12H37V18C37 22 32 24 34 28Q38 34 37 40Q37 44 32 44H16Q11 44 11 40C10 30 17 28 12 21L11 18Z",
        "M10 15H38V45H10Z",
        "M19 8V3H29V8M11 18H37M13 32H35",
        "M18 21Q21 25 19 28",
    ),
    Thermos(
        "M14 5Q14 3 18 3H30Q34 3 34 5V14L37 16V40Q37 44 32 44H16Q11 44 11 40V16L14 14Z",
        "M9 17H39V39H9Z",
        "M11 17H37M11 39H37M15 10H33",
        "M17 21V32",
    ),
    Pitcher(
        "M4 9H34V16L37 35Q38 44 30 44H13Q5 44 6 35L10 16Z",
        "M6 22Q12 16 23 21Q31 24 38 19L40 44H5Z",
        "M34 12C49 9 48 31 37 30M26 17H32M26 24H33M26 31H34",
        "M15 17L13 32",
    ),
    Mug(
        "M5 16H36V29Q36 42 24 42H17Q5 42 5 29Z",
        "M4 23Q12 19 21 23T38 22V45H4Z",
        "M36 20C48 17 48 35 35 34M8 43H36",
        "M11 22V28",
    ),
    Latte(
        "M6 8H35V37Q35 43 29 43H12Q6 43 6 37Z",
        "M5 16Q15 12 23 16T36 15V44H5Z",
        "M36 14C49 11 49 34 36 31",
        "M12 15V31",
    ),
    Espresso(
        "M8 21H35V29Q35 41 23 41H20Q8 41 8 29Z",
        "M7 25H36V42H7Z",
        "M35 23C47 20 46 34 35 34M4 42H42",
        "M14 26L15 31",
    ),
    Straw(
        "M8 14H40L36 40Q36 44 32 44H16Q12 44 12 40Z",
        "M6 22Q16 25 24 21T43 21V46H6Z",
        "M25 13L30 4H38",
        "M15 22L17 33",
    ),
    Slush(
        "M8 17Q9 5 24 5Q39 5 40 17L36 40Q36 44 32 44H16Q12 44 12 40Z",
        "M6 17C11 3 20 19 25 14Q32 8 41 16V45H8Z",
        "M7 18H41M26 15L33 3H40",
        "M15 24L16 33",
    ),
    Shaker(
        "M13 7H18V3H30V7H35L40 14L36 40Q36 44 31 44H17Q12 44 12 40L8 14Z",
        "M9 21Q17 18 23 21T40 21V46H9Z",
        "M17 7H31M9 14H39M27 22H34M29 28H34M27 34H33",
        "M15 19L17 34",
    ),
    Coconut(
        "M12 12H36C54 30 37 44 24 44C11 44 -6 30 12 12Z",
        "M3 15Q25 21 45 15V44H3Z",
        "M10 16Q23 21 38 16M22 12L17 4H9M31 27L29 34M37 26L35 31",
        "M11 24Q10 28 14 31",
    ),
    Milk(
        "M9 16L15 9V4H33V9L39 16V43H9Z",
        "M7 19H42V45H7Z",
        "M9 16H39M15 9H33M31 16V43",
        "M14 21V33",
    ),
    Can(
        "M13 5H35Q33 8 37 13V38L34 43H14L11 38V13Q15 8 13 5Z",
        "M9 13H40V37H9Z",
        "M13 13H35M13 38H35",
        "M15 17V23",
    ),
    Bowl(
        "M3 20H45Q43 39 30 41H18Q5 39 3 20Z",
        "M2 23H46V43H2Z",
        "M15 43H33M4 27H44",
        "M13 32L16 35",
    ),
    ;

    val body = vesselPath(bodyData)
    val drink = vesselPath(drinkData)
    val trim = vesselPath(trimData)
    val reflection = vesselPath(reflectionData)
}

internal fun vesselPath(d: String) = PathParser().parsePathString(d).toPath()
