import EnemyType.{Doughnut, TestEnemy}
import ProjectileType.{Piping, Sprinkle}
import TileType.Path
import TowerType.{PipingBag, SprinkleGun}
import scalafx.Includes.jfxColor2sfx
import scalafx.scene.canvas.{Canvas, GraphicsContext}
import scalafx.scene.paint.Color
import scalafx.scene.image.Image

class Renderer(val mapManager: MapManager, val tileSize: Int):

  private val grid = mapManager.getTileGrid.get // TODO: Replace get

  val canvas = new Canvas(grid.cols * tileSize, grid.rows * tileSize)

  private val graphics: GraphicsContext = canvas.graphicsContext2D


  // Activates the other methods
  def render(enemies: Seq[Enemy], towers: Seq[Tower], projectiles: Seq[Projectile], menu: BuildMenu, isPaused: Boolean, isAlive: Boolean, hasWon: Boolean) =
    clear()
    drawMap()
    drawEnemy(enemies)
    drawProjectile(projectiles)
    drawTower(towers, enemies)
    drawMenu(menu)

    if menu.activeTile.isDefined then
      menu.activeTile.foreach( tile =>
        tile.updateAnimation()
        val selectFrames = Array(selectedTile1, selectedTile2, selectedTile3, selectedTile4)
        val frame = selectFrames(tile.currentAnimFrame)
        graphics.drawImage(frame, tile.x, tile.y, tileSize, tileSize)
      )

    graphics.save()
    if isPaused then
      graphics.fill = Color.rgb(0, 0, 0, 0.5)
      graphics.fillRect(0, 0, canvas.width.value, canvas.height.value)
      graphics.fill = Color.White
      graphics.font = scalafx.scene.text.Font.font("Arial", 30)
      graphics.fillText("PAUSED", canvas.width.value / 2 - 50, canvas.height.value / 2)
      graphics.restore()

    graphics.save()
    if !isAlive then
      graphics.fill = Color.rgb(0, 0, 0, 0.5)
      graphics.fillRect(0, 0, canvas.width.value, canvas.height.value)
      graphics.fill = Color.White
      graphics.font = scalafx.scene.text.Font.font("Arial", 30)
      graphics.fillText("GAME OVER", canvas.width.value / 2 - 90, canvas.height.value / 2)
      graphics.restore()

    graphics.save()
    if hasWon then
      graphics.fill = Color.rgb(0, 0, 0, 0.5)
      graphics.fillRect(0, 0, canvas.width.value, canvas.height.value)
      graphics.fill = Color.White
      graphics.font = scalafx.scene.text.Font.font("Arial", 30)
      graphics.fillText("YOU WON!", canvas.width.value / 2 - 80, canvas.height.value / 2)
      graphics.restore()


  private def drawMenu(menu: BuildMenu) =
    if menu.isOpen then

      val yOffset = 0 // TODO: If menu would pop up too high, place menu under the selected tile
      val width = menu.towerOptions.size * (menu.buttonSize + menu.padding) + menu.padding

      graphics.fill = Color.Grey
      graphics.fillRoundRect(menu.x - 5, menu.y - yOffset, width, menu.buttonSize + 20, 50, 50)

      menu.towerOptions.zipWithIndex.foreach( (TowerType, index) =>
        val buttonX = menu.x + index * (menu.buttonSize + menu.padding)

        graphics.drawImage(TowerType.topImage, buttonX, menu.y - yOffset, menu.buttonSize, menu.buttonSize)

        graphics.fill = Color.Red
        graphics.font = scalafx.scene.text.Font.font("Arial", 15)
        graphics.fillText(s"${TowerType.cost}", buttonX, menu.y - yOffset + 65)
      )

  //Draws a tower
  private def drawTower(towers: Seq[Tower], enemies: Seq[Enemy]) = // TODO: Add bottom to sprinkle gun
    val size = tileSize

    val sprinkleGunFrames = Array(sprinkleGunTop1, sprinkleGunTop2, sprinkleGunTop3, sprinkleGunTop4)
    val pipingBagFrames = Array(pipingBagTop1, pipingBagTop2, pipingBagTop3, pipingBagTop4)

    towers.foreach( tower =>
      graphics.save()
      graphics.translate(tower.x, tower.y)

      tower.towerType match
        case SprinkleGun =>
          graphics.drawImage(sprinkleGunBottom, -size/2, -size/2, size, size)
        case PipingBag =>
          graphics.drawImage(sprinkleGunBottom, -size/2, -size/2, size, size)

      val angle = tower.findAngle(enemies)
      graphics.rotate(angle)

      tower.towerType match
        case SprinkleGun =>
          val frame = sprinkleGunFrames(tower.currentAnimFrame)
          graphics.drawImage(frame, -size/2, -size/2, size, size)
        case PipingBag =>
          val frame = pipingBagFrames(tower.currentAnimFrame)
          graphics.drawImage(frame, -size/2, -size/2, size, size)

      graphics.restore()
    )

  private def drawProjectile(projectiles: Seq[Projectile]): Unit =
    val size = 5 // TODO: Make a size val unique to projectiles maybe
    
    for projectile <- projectiles do

      val x = projectile.x - size / 2
      val y = projectile.y - size / 2

      projectile.projectileType match
        case Sprinkle =>
          val colors = Array(Color.Red, Color.Blue, Color.Yellow, Color.Green)
          graphics.fill = colors(projectile.tower.currentAnimFrame)
          graphics.fillRect(x, y, size / 2, size)
        case Piping =>
          graphics.fill = Color.MintCream
          graphics.fillRect(x, y, size / 2, size)

  // Draws an enemy
  private def drawEnemy(enemies: Seq[Enemy]): Unit =
    val size = 50 // TODO: Handle scaling in picture

    val doughnutFrames = Array(doughnut1, doughnut2, doughnut3, doughnut4)

    enemies.foreach( enemy =>
      val x = enemy.x - tileSize / 2
      val y = enemy.y - tileSize / 2

      enemy.enemyType match
        case Doughnut =>
          val frame = doughnutFrames(enemy.currentAnimFrame)
          graphics.drawImage(frame, enemy.x - size / 2, enemy.y - size / 2, size, size)
        case TestEnemy => graphics.fillOval(enemy.x - size / 2, enemy.y - size / 2, size, size)

      if enemy.isSlowed then
        if piping1 != null then
          graphics.drawImage(piping1, enemy.x - size / 2, enemy.y - size / 2, size, size)
    )

  // Clears the map
  private def clear(): Unit =
    graphics.setTransform(1, 0, 0, 1, 0, 0)
    graphics.setFill(Color.Black)
    graphics.fillRect(0, 0, canvas.width.value, canvas.height.value)

  // Draws the map
  private def drawMap(): Unit =
    mapManager.getTileGrid.foreach(grid =>
      grid.foreachTile(tile =>
        val x = tile.col * tileSize
        val y = tile.row * tileSize

        if tile.tileType == TileType.Obstacle then
          drawObstacle(tile, x, y)
        else if tile.tileType == TileType.Path then
          drawPath(tile, x, y)
        else
          graphics.drawImage(grassImage, x, y, tileSize, tileSize)
      )
    )

  // Draws an obstacle based on it's desired shape
  private def drawObstacle(tile: Tile, x: Double, y: Double): Unit =
    mapManager.getObstacleShape(tile.row, tile.col) match
      case Some(ObstacleShape.TopLeft)     => graphics.drawImage(rockLU, x, y, tileSize, tileSize)
      case Some(ObstacleShape.TopRight)    => graphics.drawImage(rockRU, x, y, tileSize, tileSize)
      case Some(ObstacleShape.BottomLeft)  => graphics.drawImage(rockLD, x, y, tileSize, tileSize)
      case Some(ObstacleShape.BottomRight) => graphics.drawImage(rockRD, x, y, tileSize, tileSize)
      case _                               => graphics.drawImage(rockSingle, x, y, tileSize, tileSize)

  // Draws path tiles based on it's desired shape
  private def drawPath(tile: Tile, x: Double, y: Double): Unit =
    tile.tileType = Path

    mapManager.getPathShape(tile.row, tile.col) match
      case Some(PathShape.Horizontal)   => graphics.drawImage(pathHorizontal, x, y, tileSize, tileSize)
      case Some(PathShape.Vertical)     => graphics.drawImage(pathVertical, x, y, tileSize, tileSize)
      case Some(PathShape.TurnLeftUp)   => graphics.drawImage(pathTurnLU, x, y, tileSize, tileSize)
      case Some(PathShape.TurnLeftDown) => graphics.drawImage(pathTurnLD, x, y, tileSize, tileSize)
      case Some(PathShape.TurnUpRight)  => graphics.drawImage(pathTurnUR, x, y, tileSize, tileSize)
      case Some(PathShape.TurnDownRight)=> graphics.drawImage(pathTurnDR, x, y, tileSize, tileSize)
      case Some(PathShape.EndUp)        => graphics.drawImage(pathEndU, x, y, tileSize, tileSize)
      case Some(PathShape.EndDown)      => graphics.drawImage(pathEndD, x, y, tileSize, tileSize)
      case Some(PathShape.EndLeft)      => graphics.drawImage(pathEndL, x, y, tileSize, tileSize)
      case Some(PathShape.EndRight)     => graphics.drawImage(pathEndR, x, y, tileSize, tileSize)
      case _                            => graphics.drawImage(pathHorizontal, x, y, tileSize, tileSize)