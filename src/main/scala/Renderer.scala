import EnemyType.Doughnut
import TileType.Path
import TowerType.{SprinkleGun, TestTower}
import scalafx.Includes.jfxColor2sfx
import scalafx.scene.canvas.{Canvas, GraphicsContext}
import scalafx.scene.paint.Color
import scalafx.scene.image.Image

class Renderer(val mapManager: MapManager, val tileSize: Int):

  private val grid = mapManager.getTileGrid.get // TODO: Replace get

  val canvas = new Canvas(grid.cols * tileSize, grid.rows * tileSize)

  private val graphics: GraphicsContext = canvas.graphicsContext2D

  // Activates the other methods
  def render(enemies: Seq[Enemy], towers: Seq[Tower], projectiles: Seq[Projectile]) =
    clear()
    drawMap()
    drawEnemy(enemies)
    drawTower(towers)
    drawProjectile(projectiles)

  //Draws a tower
  private def drawTower(towers: Seq[Tower]) = // TODO: Add sprites and shii
    val size = 20

    towers.foreach( tower =>

      val x = tower.x - size / 2
      val y = tower.y - size / 2

      tower.towerType match
        case SprinkleGun =>
          graphics.fill = Color.Blue
          graphics.fillRect(x, y, size, size)
        case TestTower =>
          graphics.fill = Color.Green
          graphics.fillRect(x, y, size, size)
    )

  private def drawProjectile(projectiles: Seq[Projectile]): Unit =
    val size = 5 // TODO: Make a size val unique to projectiles maybe

    graphics.fill = Color.Red
    
    for projectile <- projectiles do

      val x = projectile.x - size / 2
      val y = projectile.y - size / 2

      graphics.fillRect(x, y, size / 2, size)

  // Draws an enemy
  private def drawEnemy(enemies: Seq[Enemy]): Unit =
    val size = 30 // TODO: Make a size val to unique enemies

    // graphics.fill = Color.Red

    enemies.foreach( enemy =>

      val x = enemy.x - tileSize / 2
      val y = enemy.y - tileSize / 2

      enemy.enemyType match
        case Doughnut => graphics.drawImage(doughnut1, x, y, size, size)
        case _ => graphics.fillOval(enemy.x - size / 2, enemy.y - size / 2, size, size)
    )

  // Clears the map
  private def clear(): Unit =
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