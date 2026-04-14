import EnemyType.{Croissant, Doughnut, IceCream}
import ProjectileType.{FlourBomb, Pin, Piping, Sprinkle}
import TileType.Path
import TowerType.{EggTimer, FlourMortar, PipingBag, RollingPin, SprinkleGun}
import scalafx.Includes.jfxColor2sfx
import scalafx.scene.canvas.{Canvas, GraphicsContext}
import scalafx.scene.paint.Color
import scalafx.scene.image.Image
import scalafx.scene.text.{Font, FontWeight}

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
  def render(state: GameState, gameEngine: Option[GameEngine], buildMenu: BuildMenu, towerMenu: TowerMenu, levels: Array[Level]) =
    clear()

    state match
      case GameState.LevelSelect =>
        drawLevelSelect(levels)

      case GameState.DifficultySelect =>
        drawLevelSelect(levels)
        drawDifficultyMenu()

      case GameState.Playing =>
        gameEngine.foreach(engine =>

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

            drawMap(engine.mapManager)
            graphics.drawImage(gradient, 0, 0)
            drawMenuBar(engine)
            drawEnemy(engine.enemies.toSeq)
            drawDeath(engine)
            drawTower(engine.towers.toSeq, engine.enemies.toSeq)
            drawProjectile(engine)
            drawTileSelect(buildMenu)
            if buildMenu.isOpen then drawBuildMenu(buildMenu, engine)
            if towerMenu.isOpen then drawTowerMenu(towerMenu, engine)
            if engine.isPaused then drawPauseMenu(engine)
            graphics.restore()
            //if engine.isPaused then drawOverlay("PAUSED")
            if !engine.player.isAlive then drawOverlay("GAME OVER!\nPlayer out of HP!")
            if engine.hasWon then drawOverlay("YOU WON!\nEnemies defeated!")
        )
      case _ => ()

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

  def drawPauseMenu(engine: GameEngine) =
    if engine.isPaused then
      val centerX = Config.centerX
      val centerY = Config.centerY

      // Panel
      val panelX = centerX - basicPanel.width.value / 2
      val panelY = centerY - basicPanel.height.value / 2

      graphics.drawImage(basicPanel, panelX, panelY)

      // Label
      val difficultyX = centerX - pauseLabel.width.value / 2
      val difficultyY = centerY - (pauseLabel.height.value / 2) - 130

      graphics.drawImage(pauseLabel, difficultyX, difficultyY)

      // Buttons
      val resumeX = centerX - resumeLabel.width.value / 2
      val resumeY = centerY - (resumeLabel.height.value / 2) - 130 + Config.labelSpacing * 1.5
      val restartX = centerX - restartLabel.width.value / 2
      val restartY = resumeY + Config.labelSpacing
      val quitX = centerX - quitLabel.width.value / 2
      val quitY = restartY + Config.labelSpacing

      graphics.drawImage(resumeLabel, resumeX, resumeY )
      graphics.drawImage(restartLabel, restartX, restartY)
      graphics.drawImage(quitLabel, quitX, quitY)


  def drawMenuBar(engine: GameEngine) =

    // Money
    val coinX = Config.tileSize
    val moneyX = coinX + Config.tileSize

    graphics.drawImage(coin, coinX, 0)

    graphics.fill = Color.White
    graphics.font = Font.font("American Typewriter", FontWeight.Bold, 27)
    graphics.fillText(s"${engine.player.money}", moneyX, Config.tileSize / 2 + 10)

    // Wave indicator
    graphics.font = Font.font("American Typewriter", FontWeight.Bold, 27)
    graphics.fillText("Wave:", Config.tileSize * 7 - 15, Config.tileSize / 2 + 10)
    graphics.fillText(s"${engine.waveManager.waveIndex + 1} / ${engine.waveManager.waveAmount}", Config.tileSize * 8 + 30 - 30, Config.tileSize / 2 + 10)

    // Pause and play
    val buttonX = Config.defaultWidth - Config.tileSize * 2

    if engine.isPaused then graphics.drawImage(playButton, buttonX, 0) else graphics.drawImage(pauseButton, buttonX, 0)

  private def drawStars(levels: Array[Level]) =
    val achievements = Save.load()

    levels.zipWithIndex.foreach( (level, index) =>
      val x = level.x
      val y = level.y
      val stars = achievements.levels.getOrElse(level.id, Achievement()).starCount

      for i <- 0 until 3 do
        val starX = x + (i * 30)

        if i < stars then
          graphics.drawImage(star, x + i * 30, y + 170, 30, 30)
        else
          graphics.drawImage(starShadow, x + i * 30, y + 170, 30, 30)
    )

  private def drawLevelSelect(levels: Array[Level]) =
    graphics.drawImage(bgLevelSelect, 0, 0)

    val spacing = 50

    levels.zipWithIndex.foreach( (level, index) =>
      val thumbnailWidth = level.thumbnailWidth
      val thumbnailHeight = level.thumbnailHeight
      val x = 100 + index * (thumbnailWidth + spacing)
      val y = 200

      level.x = x
      level.y = y

      graphics.fill = Color.Grey
      graphics.fillRoundRect(x, y, thumbnailWidth, thumbnailHeight, 20, 20)

      if level.thumbnail != null then
        graphics.drawImage(level.thumbnail, x, y, thumbnailWidth, thumbnailHeight)

      graphics.fill = Color.White
      graphics.font = Font.font("Arial", 30)
      graphics.fillText(level.name, x, y + 160)
    )
    drawStars(levels)

  private def drawBuildMenu(menu: BuildMenu, engine: GameEngine) =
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

        graphics.drawImage(TowerType.thumbnail, buttonX, menu.y - yOffset, menu.buttonSize, menu.buttonSize)

        if engine.player.money >= TowerType.cost then graphics.fill = Color.LightGreen
        else graphics.fill = Color.Red
        graphics.font = scalafx.scene.text.Font.font("Arial", Config.tileSize / 5)
        graphics.fillText(s"${TowerType.cost}", priceX, menu.y + Config.tileSize / 1.1)
      )

  //Draws a tower
  private def drawTower(towers: Seq[Tower], enemies: Seq[Enemy]) =
    val size = tileSize

    towers.foreach( tower =>
      graphics.save()
      graphics.translate(tower.x, tower.y)

      tower.towerType match
        case EggTimer => ()
        case _ =>
          graphics.drawImage(gunBottom, -size/2, -size/2, size, size)

      val angle = tower.findAngle(enemies)
      graphics.rotate(angle)

      tower.towerType match
        case SprinkleGun =>
          graphics.drawImage(tower.currentFrames(tower.currentAnimFrame), -size/2, -size/2, size, size)
        case PipingBag =>
          graphics.drawImage(tower.currentFrames(tower.currentAnimFrame), -size/2, -size/2, size, size)
        case RollingPin =>
          graphics.drawImage(tower.currentFrames(tower.currentAnimFrame), -size/2, -size/2, size, size)
        case FlourMortar =>
          graphics.drawImage(tower.currentFrames(tower.currentAnimFrame), -size/2, -size/2, size, size)
        case EggTimer =>
          graphics.drawImage(tower.currentFrames(tower.currentAnimFrame), -size/2, -size/2, size, size)

      if tower.isBoosted then
        graphics.fill = Color.rgb(255, 219, 130, 0.3)
        graphics.fillOval(-size/2, -size/2, size, size)

      graphics.restore()
    )

  private def drawDifficultyMenu() =
    val centerX = Config.centerX
    val centerY = Config.centerY

    // Panel
    val panelX = centerX - basicPanel.width.value / 2
    val panelY = centerY - basicPanel.height.value / 2

    graphics.drawImage(basicPanel, panelX, panelY)

    // Label
    val difficultyX = centerX - difficultyLabel.width.value / 2
    val difficultyY = centerY - (difficultyLabel.height.value / 2) - 130

    graphics.drawImage(difficultyLabel, difficultyX, difficultyY)

    // Buttons
    val normalX = centerX - mediumRoast.width.value / 2
    val normalY = centerY - (mediumRoast.height.value / 2) - 130 + Config.labelSpacing * 1.5
    val hardX = centerX - burnt.width.value / 2
    val hardY = normalY + Config.labelSpacing

    graphics.drawImage(mediumRoast, normalX, normalY )
    graphics.drawImage(burnt, hardX, hardY)



  private def drawTowerMenu(menu: TowerMenu, engine: GameEngine) =
    if menu.isOpen then
      val upgradeCost = menu.activeTower.map( _.upgradeCost ).getOrElse(0)
      val sellValue = menu.activeTower.map( _.sellValue() ).getOrElse(0)
      val range = menu.activeTower.map( _.range ).getOrElse(0.0) * 2

      val yOffset = 0
      val width = menu.totalWidth
      val height = menu.buttonSize + menu.padding * 2
      val arc = Config.tileSize / 1.3
      val imagePadding = 20

      // Range indicator
      graphics.fill = Color.rgb(0, 255, 10, 0.3)
      val offsetX = menu.centerX - range / 2
      val offsetY = menu.centerY - range / 2
      graphics.fillOval(offsetX, offsetY, range, range)

      // Background
      graphics.fill = Color.Grey
      graphics.fillRoundRect(menu.x, menu.y, width, height, arc, arc)

      menu.activeTower match
        case Some(eggTimer: EggTimer) =>
          val boostX = menu.x + menu.padding + imagePadding / 2
          val isReady = eggTimer.reloadTime <= 0

          graphics.fill = if isReady then Color.Yellow else Color.Red
          graphics.fillRect(boostX, menu.y - yOffset + imagePadding, menu.buttonSize - imagePadding, menu.buttonSize - imagePadding)

          val boostTextX = boostX + menu.buttonSize / 4
          graphics.fill = Color.White
          graphics.font = scalafx.scene.text.Font.font("Arial", Config.tileSize / 5)
          val label = if isReady then "READY" else s"${(eggTimer.reloadTime / 60).toInt}s"
          graphics.fillText(label, boostTextX, menu.y + Config.tileSize / 1.1)

        case _ =>
          // Upgrade stuff
          if menu.upgradeAvail then
            val upgradeX = menu.x + menu.padding + imagePadding / 2
            val upgradePriceX = upgradeX + menu.buttonSize / 4

            //graphics.drawImage(TowerType.topFrames.head, buttonX, menu.y - yOffset, menu.buttonSize, menu.buttonSize)
            graphics.fill = Color.Green
            graphics.fillRect(upgradeX, menu.y - yOffset + imagePadding, menu.buttonSize - imagePadding, menu.buttonSize - imagePadding)

            if engine.player.money >= upgradeCost then graphics.fill = Color.LightGreen
            else graphics.fill = Color.Red

            graphics.font = scalafx.scene.text.Font.font("Arial", Config.tileSize / 5)
            graphics.fillText(s"${upgradeCost}", upgradePriceX, menu.y + Config.tileSize / 1.1)

      // Sell stuff
      val sellIndex = if menu.activeTower.get.isInstanceOf[EggTimer] || menu.upgradeAvail then 1 else 0
      val sellX = menu.x + menu.padding + sellIndex * (menu.buttonSize + menu.padding) + imagePadding / 2
      val sellPriceX = sellX + menu.buttonSize / 4

      graphics.fill = Color.Red
      graphics.fillRect(sellX, menu.y - yOffset + imagePadding, menu.buttonSize - imagePadding, menu.buttonSize - imagePadding)

      graphics.fill = Color.LightGreen
      graphics.font = scalafx.scene.text.Font.font("Arial", Config.tileSize / 5)
      graphics.fillText(s"${sellValue}", sellX, menu.y + Config.tileSize / 1.1)


  private def drawProjectile(engine: GameEngine): Unit =
    val projectiles = engine.getProjectiles
    val enemies = engine.enemies.toSeq
    
    for projectile <- projectiles do
      val size = tileSize / 16
      val x = projectile.x - size / 2
      val y = projectile.y - size / 2

      graphics.save()
      graphics.translate(projectile.x, projectile.y)

      graphics.rotate(projectile.rotationAngle)

      projectile.projectileType match
        case Sprinkle =>
          val colors = Array(Color.Red, Color.Blue, Color.Yellow, Color.Green)
          graphics.fill = colors(projectile.tower.currentAnimFrame)
          graphics.fillRect(-size / 4, -size, size / 2, size * 2)
        case Piping =>
          graphics.fill = Color.MintCream
          graphics.fillRect(-size / 4, -size, size / 2, size)
        case Pin =>
          if projectile.hitEnemies.size < 6 then
            graphics.drawImage(projectile.animationFrames(projectile.currentAnimFrame), -tileSize / 2, -tileSize / 2, tileSize, tileSize)
        case FlourBomb =>
          graphics.drawImage(projectile.animationFrames(projectile.currentAnimFrame), -tileSize / 2, -tileSize / 2, tileSize, tileSize)

      graphics.restore()

  // Draws an enemy
  private def drawEnemy(enemies: Seq[Enemy]): Unit =
    val size = tileSize

    val pipingFrames = Array(piping1, piping2, piping3, piping4)

    enemies.foreach( enemy =>
      val x = enemy.x - tileSize / 2
      val y = enemy.y - tileSize / 2

      val healthBar = enemy.healthBar

      // Health bar background
      graphics.fill = Color.rgb(133, 0, 55, 0.3)
      val locationX = x + healthBar.bgOffsetX
      val locationY = y - tileSize / 25
      graphics.fillRoundRect(locationX, locationY, healthBar.bgWidth, healthBar.bgHeight, healthBar.arc, healthBar.arc)

      // Health bar health
      val padding = healthBar.padding
      graphics.fill = Color.rgb(255, 114, 172, 1)
      graphics.fillRoundRect(locationX + padding / 2, locationY + padding / 2, healthBar.newWidth(), healthBar.bgHeight - padding, 5, 5)

      enemy.enemyType match
        case Doughnut =>
          graphics.drawImage(Doughnut.frames(enemy.currentAnimFrame), x, y, size, size)
        case Croissant =>
          graphics.drawImage(Croissant.frames(enemy.currentAnimFrame), x, y, size, size)
        case IceCream =>
          val range = enemy.iceCreamRange * 2
          val offsetX = enemy.x - range / 2
          val offsetY = enemy.y - range / 2
          graphics.fill = Color.rgb(130, 200, 255, 0.3)
          graphics.fillOval(offsetX, offsetY, range, range)
          graphics.drawImage(IceCream.frames(enemy.currentAnimFrame), x, y, size, size)

      if enemy.isSlowed then
        if piping1 != null then
          graphics.drawImage(pipingFrames(enemy.currentAnimFrame), x, y, size, size)
    )

  def drawDeath(engine: GameEngine) =
    engine.deadEnemies.foreach( enemy =>
      val x = enemy.x - tileSize / 2
      val y = enemy.y - tileSize / 2
      val size = tileSize
      graphics.drawImage(enemy.deathFrames(enemy.deathAnimFrame), x, y, size, size)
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