import scalafx.scene.image.Image

// Grass
val grassImage = Image(getClass.getResource("/graphics/grass.png").toExternalForm)

// Paths
val pathHorizontal = Image(getClass.getResource("/graphics/path_horizontal.png").toExternalForm)
val pathVertical = Image(getClass.getResource("/graphics/path_vertical.png").toExternalForm)
val pathTurnLU = Image(getClass.getResource("/graphics/path_turn_lu.png").toExternalForm)
val pathTurnLD = Image(getClass.getResource("/graphics/path_turn_ld.png").toExternalForm)
val pathTurnUR = Image(getClass.getResource("/graphics/path_turn_ur.png").toExternalForm)
val pathTurnDR = Image(getClass.getResource("/graphics/path_turn_dr.png").toExternalForm)
val pathEndU = Image(getClass.getResource("/graphics/path_end_u.png").toExternalForm)
val pathEndD = Image(getClass.getResource("/graphics/path_end_d.png").toExternalForm)
val pathEndL = Image(getClass.getResource("/graphics/path_end_l.png").toExternalForm)
val pathEndR = Image(getClass.getResource("/graphics/path_end_r.png").toExternalForm)

// Obstacles

// Large obstacle
val rockRU = Image(getClass.getResource("/graphics/rock_ru.png").toExternalForm)
val rockRD = Image(getClass.getResource("/graphics/rock_rd.png").toExternalForm)
val rockLD = Image(getClass.getResource("/graphics/rock_ld.png").toExternalForm)
val rockLU = Image(getClass.getResource("/graphics/rock_lu.png").toExternalForm)

// Single obstacle
val rockSingle = Image(getClass.getResource("/graphics/rock_s.png").toExternalForm)

// Enemies

// Doughnut
val doughnut1 = Image(getClass.getResource("/graphics/doughnut_1.png").toExternalForm)

// Croissant


// Towers

// Sprinklegun
val sprinklegunTop = Image(getClass.getResource("/graphics/sprinklegun_top.png").toExternalForm)
val sprinklegunBottom = Image(getClass.getResource("/graphics/sprinklegun_bottom.png").toExternalForm)

// Test gun
val testgunTop = Image(getClass.getResource("/graphics/testgun_top.png").toExternalForm)