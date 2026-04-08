import EnemyType.{Doughnut, Croissant}
import ProjectileType.{Piping, Sprinkle}
import TileType.Path
import TowerType.{PipingBag, SprinkleGun}
import scalafx.Includes.jfxColor2sfx
import scalafx.scene.canvas.{Canvas, GraphicsContext}
import scalafx.scene.paint.Color
import scalafx.scene.image.Image
import scalafx.scene.text.Font

class Renderer(val width: Double, val height: Double):
  val tileSize = Config.tileSize
  val canvas = new Canvas(width, height)
  private val graphics: GraphicsContext = canvas.graphicsContext2D

  def drawOverlay(text: String) =
    graphics.save()
      graphics.fill = Color.rgb(0, 0, 0, 0.5)
      graphics.fillRect(0, 0, canvas.width.value, canvas.height.value)
      graphics.fill = Color.White
      graphics.font = scalafx.scene.text.Font.font("Arial", 30)
      graphics.fillText(text, canvas.width.value / 2 - 50, canvas.height.value / 2)
      graphics.restore()

  // Activates the other methods
  def render(state: GameState, gameEngine: Option[GameEngine], buildMenu: BuildMenu, isPaused: Boolean) =
    clear()

    gameEngine.foreach( engine =>
      val width = engine.mapManager.width * tileSize
      val heigth = engine.mapManager.heigth * tileSize

      if width > 0 && heigth > 0 then
        val scaleX = canvas.width.value / width
        val scaleY = canvas.height.value / heigth

        val scale = Math.min(scaleX, scaleY)

        val offsetX = (canvas.width.value - (width * scale)) / 2
        val offsetY = (canvas.height.value - (height * scale)) / 2

        graphics.save()
        graphics.translate(offsetX, offsetY)
        graphics.scale(scale, scale)

        state match
          case GameState.LevelSelect =>
            graphics.fill = Color.White
            graphics.font = scalafx.scene.text.Font.font("Arial", 30)
            graphics.fillText("CLICK ANYWHERE TO START (TEST)", 400, 400)
          case GameState.Playing =>
            gameEngine.foreach(engine =>
              drawMap(engine.mapManager)
              drawEnemy(engine.enemies.toSeq)
              drawTower(engine.towers.toSeq, engine.enemies.toSeq)
              drawProjectile(engine.getProjectiles)
              if isPaused then drawOverlay("PAUSED")
              if !engine.player.isAlive then drawOverlay("GAME OVER")
              if engine.waveManager.hasWon then drawOverlay("YOU WON!")
              if buildMenu.isOpen then drawMenu(buildMenu, engine)
            )
          case _ => ()
      drawTileSelect(buildMenu)
        graphics.restore()
    )

  def screenToGame(screenX: Double, screenY: Double, engine: GameEngine): (Double, Double) =
    val width = engine.mapManager.width * tileSize
    val height = engine.mapManager.heigth * tileSize
    val scale = Math.min(canvas.width.value / width, canvas.height.value / height)
    val offsetX = (canvas.width.value - (width * scale)) / 2
    val offsetY = (canvas.height.value - (height * scale)) / 2
    ( (screenX - offsetX) / scale, (screenY - offsetY) / scale )

  def drawTileSelect(buildMenu: BuildMenu) =
    if buildMenu.activeTile.isDefined then // TODO: Make own method
      buildMenu.activeTile.foreach( tile =>
        tile.updateAnimation()
        val selectFrames = Array(selectedTile1, selectedTile2, selectedTile3, selectedTile4)
        val frame = selectFrames(tile.currentAnimFrame)
        graphics.drawImage(frame, tile.x, tile.y, tileSize, tileSize)
      )

  private def drawLevelSelect(levels: Array[Level]) =
    graphics.fill = Color.Black
    graphics.fillRect(0, 0, canvas.width.value, canvas.height.value)

    levels.zipWithIndex.foreach( (level, index) =>
      val x = 100 + (index * 200)
      val y = 200

      graphics.drawImage(level.thumbnail, x, y, 150, 200)

      graphics.fill = Color.White
      graphics.font = Font.font("Arial", 30)
      graphics.fillText(level.name, x, y + 130)
    )

  private def drawMenu(menu: BuildMenu, engine: GameEngine) =
    if menu.isOpen then

      val yOffset = 0
      val width = menu.totalWidth
      val height = menu.buttonSize + menu.padding * 2
      val arc = Config.tileSize / 1.3

      graphics.fill = Color.Grey
      graphics.fillRoundRect(menu.x, menu.y, width, height, arc, arc)

      menu.towerOptions.zipWithIndex.foreach( (TowerType, index) =>
        val buttonX = menu.x + menu.padding + index * (menu.buttonSize + menu.padding)
        val priceX = buttonX + menu.buttonSize / 4

        graphics.drawImage(TowerType.topFrames.head, buttonX, menu.y - yOffset, menu.buttonSize, menu.buttonSize)

        if engine.player.money >= TowerType.cost then graphics.fill = Color.LightGreen
        else graphics.fill = Color.Red
        graphics.font = scalafx.scene.text.Font.font("Arial", Config.tileSize / 5)
        graphics.fillText(s"${TowerType.cost}", priceX, menu.y + Config.tileSize / 1.1)
      )

  //Draws a tower
  private def drawTower(towers: Seq[Tower], enemies: Seq[Enemy]) =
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
          graphics.drawImage(SprinkleGun.topFrames(tower.currentAnimFrame), -size/2, -size/2, size, size)
        case PipingBag =>
          graphics.drawImage(PipingBag.topFrames(tower.currentAnimFrame), -size/2, -size/2, size, size)

      graphics.restore()
    )

  private def drawProjectile(projectiles: Seq[Projectile]): Unit =
    val size = tileSize / 16
    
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
    val size = tileSize

    val pipingFrames = Array(piping1, piping2, piping3, piping4)

    enemies.foreach( enemy =>
      val x = enemy.x - tileSize / 2
      val y = enemy.y - tileSize / 2

      enemy.enemyType match
        case Doughnut =>
          graphics.drawImage(Doughnut.frames(enemy.currentAnimFrame), enemy.x - size / 2, enemy.y - size / 2, size, size)
        case Croissant =>
          graphics.drawImage(Croissant.frames(enemy.currentAnimFrame), enemy.x - size / 2, enemy.y - size / 2, size, size)

      if enemy.isSlowed then
        if piping1 != null then
          graphics.drawImage(pipingFrames(enemy.currentAnimFrame), enemy.x - size / 2, enemy.y - size / 2, size, size)
    )

  // Clears the map
  private def clear(): Unit =
    graphics.setTransform(1, 0, 0, 1, 0, 0)
    graphics.setFill(Color.Black)
    graphics.fillRect(0, 0, canvas.width.value, canvas.height.value)

  // Draws the map
  private def drawMap(mapManager: MapManager): Unit =
    mapManager.getTileGrid.foreach(grid =>
      grid.foreachTile(tile =>
        val x = tile.col * tileSize
        val y = tile.row * tileSize

        if tile.tileType == TileType.Obstacle then
          drawObstacle(tile, x, y, mapManager)
        else if tile.tileType == TileType.Path then
          drawPath(tile, x, y, mapManager)
        else
          graphics.drawImage(grassImage, x, y, tileSize, tileSize)
      )
    )

  // Draws an obstacle based on it's desired shape
  private def drawObstacle(tile: Tile, x: Double, y: Double, mapManager: MapManager): Unit =
    mapManager.getObstacleShape(tile.row, tile.col) match
      case Some(ObstacleShape.TopLeft)     => graphics.drawImage(rockLU, x, y, tileSize, tileSize)
      case Some(ObstacleShape.TopRight)    => graphics.drawImage(rockRU, x, y, tileSize, tileSize)
      case Some(ObstacleShape.BottomLeft)  => graphics.drawImage(rockLD, x, y, tileSize, tileSize)
      case Some(ObstacleShape.BottomRight) => graphics.drawImage(rockRD, x, y, tileSize, tileSize)
      case _                               => graphics.drawImage(rockSingle, x, y, tileSize, tileSize)

  // Draws path tiles based on it's desired shape
  private def drawPath(tile: Tile, x: Double, y: Double, mapManager: MapManager): Unit =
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