package engine

import engine.GameWorld
import entities.Enemy
import entities.EnemyType.*
import entities.projectiles.ProjectileType.*
import entities.towers.{EggTimer, Tower}
import entities.towers.TowerType.*
import map.TileType.{Obstacle, Path}
import map.{MapManager, ObstacleShape, PathShape, Tile, TileType}
import ui.{BuildMenu, TowerMenu}
import utilities.*
import scalafx.scene.canvas.{Canvas, GraphicsContext}
import scalafx.scene.image.Image
import scalafx.scene.paint.Color
import scalafx.scene.text.{Font, FontWeight}

class Renderer(val width: Double, val height: Double):
  val tileSize = Config.tileSize
  val canvas = new Canvas(width, height)
  private val graphics: GraphicsContext = canvas.graphicsContext2D

  val fixedWidth = Config.widthInCol * tileSize
  val fixedHeight = Config.heightInRow * tileSize

  // Activates the other methods
  def render(state: GameState, gameEngine: Option[GameWorld], buildMenu: BuildMenu, towerMenu: TowerMenu, levels: Array[Level]) =
    clear()

    val scale = Math.min(canvas.width.value / fixedWidth, canvas.height.value / fixedHeight)
    val offsetX = (canvas.width.value - fixedWidth * scale) / 2
    val offsetY = (canvas.height.value - fixedHeight * scale) / 2

    graphics.save()
    graphics.translate(offsetX, offsetY)
    graphics.scale(scale, scale)

    state match
      case GameState.LevelSelect =>
        drawLevelSelect(levels)

      case GameState.DifficultySelect =>
        drawLevelSelect(levels)
        drawDifficultyMenu()

      case GameState.Playing | GameState.Won | GameState.Lost =>
        gameEngine.foreach(drawPlaying(_, buildMenu, towerMenu))

  // Converts mouse coordinates into game coordinates and returns those as an (x, y) pair
  def screenToGame(screenX: Double, screenY: Double, targetW: Double, targetH: Double): (Double, Double) =
    val scale = Math.min(canvas.width.value / targetW, canvas.height.value / targetH)
    val offsetX = (canvas.width.value - (targetW * scale)) / 2
    val offsetY = (canvas.height.value - (targetH * scale)) / 2
    ( (screenX - offsetX) / scale, (screenY - offsetY) / scale )

  // Removes scaling, rotation and translation and goes back to normal coordinates.
  // Fills the canvas with a black rectangle.
  private def clear(): Unit =
    graphics.setTransform(1, 0, 0, 1, 0, 0)
    graphics.setFill(Color.Black)
    graphics.fillRect(0, 0, canvas.width.value, canvas.height.value)

  // Draws the playing, win and lose states.
  private def drawPlaying(engine: GameWorld, buildMenu: BuildMenu, towerMenu: TowerMenu) =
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
    if engine.isPaused then drawPauseMenu()
    if engine.hasWon then drawWinMenu(engine)
    if !engine.player.isAlive then drawLoseMenu()

  // Draws an image centered. Used for panels, texts etc.
  private def drawCentered(image: Image, width: Double, height: Double, offsetY: Double = 0) =
    val x = Config.centerX - width / 2
    val y = Config.centerY - height / 2 + offsetY
    graphics.drawImage(image, x, y)

  // Draws a range indicator.
  private def drawRange(x: Double, y: Double, baseColor: Color, outlineColor: Color, range: Double) =
      graphics.fill = baseColor
      val offsetX = x - range / 2
      val offsetY = y - range / 2
      graphics.fillOval(offsetX, offsetY, range, range)
      graphics.stroke = outlineColor
      graphics.lineWidth = 5
      graphics.strokeOval(offsetX, offsetY, range, range)

  // Draws the level selection state.
  private def drawLevelSelect(levels: Array[Level]) =
    graphics.drawImage(bgLevelSelect, 0, 0)

    val spacing = 50

    levels.zipWithIndex.foreach( (level, index) =>
      val totalWidth = levels.length * level.thumbnailWidth + (levels.length - 1) * spacing
      val firstX = (fixedWidth - totalWidth) / 2
      val x = firstX + index * (level.thumbnailWidth + spacing)
      val y = fixedHeight / 2 - level.thumbnailHeight + 50

      level.x = x
      level.y = y

      graphics.drawImage(level.thumbnail, x, y, level.thumbnailWidth, level.thumbnailHeight)

      graphics.fill = Color.White
      graphics.font = Font.font("American Typewriter", FontWeight.Bold, 25)
      graphics.fillText(level.name, x, y + 160)
    )
    drawStars(levels, 30, true)

  // Draws the win menu
  private def drawWinMenu(engine: GameWorld) =
    drawCentered(basicPanel, Config.panelW, Config.panelH)
    drawCentered(winLabel, Config.winLabelW, Config.winLabelH, - 130)
    drawCentered(levelsLabel, Config.levelsLabelW, Config.levelsLabelH, - 130 + Config.labelSpacing * 3.5)
    drawStars(Array(engine.level), 100, false)

  // Draws the loss menu
  private def drawLoseMenu() =
    drawCentered(basicPanel, Config.panelW, Config.panelH)
    drawCentered(loseLabel, Config.lostLabelW, Config.lostLabelH, - 130)
    drawCentered(restartLabel, Config.restartLabelW, Config.restartLabelH, - 130 + Config.labelSpacing * 1.5)
    drawCentered(levelsLabel, Config.levelsLabelW, Config.restartLabelH, - 130 + Config.labelSpacing * 2.5)

  // Draws the pause menu
  private def drawPauseMenu() =
    drawCentered(basicPanel, Config.panelW, Config.panelH)
    drawCentered(pauseLabel, Config.pauseLabelW, Config.pauseLabelH, - 130)
    drawCentered(resumeLabel, Config.resumeLabelW, Config.resumeLabelH, - 130 + Config.labelSpacing * 1.5)
    drawCentered(restartLabel, Config.restartLabelW, Config.resumeLabelH, - 130 + Config.labelSpacing * 2.5)
    drawCentered(quitLabel, Config.quitLabelW, Config.resumeLabelH, - 130 + Config.labelSpacing * 3.5)

  // Draws a build menu
  private def drawBuildMenu(menu: BuildMenu, engine: GameWorld) =
    if menu.isOpen then
      val panelX = menu.x + tileSize / 2 - Config.buildMenuPanelW / 2
      val panelY = menu.y + tileSize / 2 - Config.buildMenuPanelH / 2

      graphics.drawImage(buildPanel, panelX, panelY)

      menu.towerOptions.zipWithIndex.foreach( (towerType, index) =>
        val buttonX = panelX + 4 * menu.padding + index * (menu.buttonSize + menu.padding)
        val priceX = buttonX + menu.buttonSize / 4

        graphics.drawImage(towerType.thumbnail, buttonX, panelY + menu.buttonSize / 2, menu.buttonSize, menu.buttonSize)

        if engine.player.money >= towerType.cost then graphics.fill = Color.LightGreen
        else graphics.fill = Color.Red
        graphics.font = scalafx.scene.text.Font.font("American Typewriter", FontWeight.Bold, Config.tileSize / 5)
        graphics.fillText(s"${towerType.cost}", priceX, menu.y + Config.tileSize / 1.1)
      )

  // Draws a difficulty menu
  private def drawDifficultyMenu() =
    drawCentered(basicPanel, Config.panelW, Config.panelH)
    drawCentered(difficultyLabel, Config.difficultyLabelW, Config.difficultyLabelH, - 130)
    drawCentered(mediumRoast, Config.easyLabelW, Config.easyLabelH, - 130 + Config.labelSpacing * 1.5)
    drawCentered(burnt, Config.hardLabelW, Config.easyLabelH, - 130 + Config.labelSpacing * 2.5)

  // Draws a tower menu
  private def drawTowerMenu(menu: TowerMenu, engine: GameWorld) =
    if menu.isOpen then
      val upgradeCost = menu.activeTower.map( _.upgradeCost ).getOrElse(0)
      val sellValue = menu.activeTower.map( _.sellValue() ).getOrElse(0)
      val range = menu.activeTower.map( _.range ).getOrElse(0.0) * 2

      val yOffset = 0
      val imagePadding = 10

      // Draws the range indicator for the tower.
      drawRange(menu.centerX, menu.centerY, Color.rgb(0, 255, 10, 0.3), Color.rgb(0, 255, 10, 0.5), range)

      // Panel
      val panelX = menu.x + Config.tileSize / 2 - Config.towerMenu1PanelW / 2
      val panelY = menu.y + Config.tileSize / 2 - Config.towerMenu1PanelH / 2

      graphics.drawImage(towerMenu1Panel, panelX, panelY)

      menu.activeTower match
        case Some(eggTimer: EggTimer) =>
          val boostX = panelX + Config.towerMenu1PanelW / 4 - 5
          val isReady = eggTimer.reloadTime <= 0

          graphics.fill = if isReady then Color.Yellow else Color.Red
          graphics.drawImage(boostIcon, boostX, menu.y - yOffset + imagePadding, menu.buttonSize - imagePadding, menu.buttonSize - imagePadding)

          val boostTextX = boostX
          graphics.fill = Color.White
          graphics.font = scalafx.scene.text.Font.font("American Typewriter", FontWeight.Bold, Config.tileSize / 5)
          val label = if isReady then "BOOST" else s"${(eggTimer.reloadTime / 60).toInt}"
          graphics.fillText(label, boostTextX, menu.y + Config.tileSize)

        case _ =>
          // Upgrade stuff
          val upgradeX = panelX + Config.towerMenu1PanelW / 4 - 5
          val upgradePriceX = upgradeX + 10

          if menu.upgradeAvail then
            graphics.drawImage(upgradeIcon, upgradeX, menu.y - yOffset + imagePadding, menu.buttonSize - imagePadding, menu.buttonSize - imagePadding)

            if engine.player.money >= upgradeCost then graphics.fill = Color.LightGreen
            else graphics.fill = Color.Red

            graphics.font = scalafx.scene.text.Font.font("American Typewriter", FontWeight.Bold, Config.tileSize / 5)
            graphics.fillText(s"${upgradeCost}", upgradePriceX, menu.y + Config.tileSize)
          else
            graphics.drawImage(maxIcon, upgradeX, menu.y - yOffset + imagePadding, menu.buttonSize - imagePadding, menu.buttonSize - imagePadding)
            graphics.drawImage(maxIcon, upgradeX, menu.y - yOffset + imagePadding, menu.buttonSize - imagePadding, menu.buttonSize - imagePadding)

      // Sell stuff
      val sellX = panelX + 3 * Config.towerMenu1PanelW / 4 - menu.buttonSize / 2 - 10
      val sellPriceX = sellX + 8

      graphics.drawImage(sellIcon, sellX, menu.y - yOffset + imagePadding, menu.buttonSize - imagePadding, menu.buttonSize - imagePadding)

      graphics.fill = Color.LightGreen
      graphics.font = scalafx.scene.text.Font.font("American Typewriter", FontWeight.Bold, Config.tileSize / 5)
      graphics.fillText(s"${sellValue}", sellPriceX, menu.y + Config.tileSize)

  // Draws the menu bar
  private def drawMenuBar(engine: GameWorld) =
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

    // Player HP
    graphics.font = Font.font("American Typewriter", FontWeight.Bold, 27)
    graphics.fillText("HP:", Config.tileSize * 4, Config.tileSize / 2 + 10)
    graphics.fillText(s"${engine.player.HP}", Config.tileSize * 4 + 60, Config.tileSize / 2 + 10)

    // Pause and play button
    val buttonX = Config.defaultWidth - Config.tileSize * 2

    if engine.isPaused then graphics.drawImage(playButton, buttonX, 0) else graphics.drawImage(pauseButton, buttonX, 0)

  // Draws the tile select indicator at selected tile.
  private def drawTileSelect(buildMenu: BuildMenu) =
    if buildMenu.activeTile.isDefined then // TODO: Make own method
      buildMenu.activeTile.foreach( tile =>
        tile.updateAnimation()
        val selectFrames = Array(selectedTile1, selectedTile2, selectedTile3, selectedTile4)
        val frame = selectFrames(tile.currentAnimFrame)
        graphics.drawImage(frame, tile.x, tile.y, tileSize, tileSize)
      )

  // Draws the tower bottom and top. Also rotates the image based on enemy and tower angle.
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

      graphics.drawImage(tower.currentFrames(tower.currentAnimFrame), -size/2, -size/2, size, size)

      if tower.isBoosted then
        graphics.fill = Color.rgb(255, 219, 130, 0.3)
        graphics.fillOval(-size/2, -size/2, size, size)

      graphics.restore()
    )

  // Draws an enemy and its health bar. Also draws piping (slowing effect) animation.
  private def drawEnemy(enemies: Seq[Enemy]): Unit =
    val size = tileSize
    val bossSize = size * 1.3

    val pipingFrames = Array(piping1, piping2, piping3, piping4)

    enemies.foreach( enemy =>
      val x = enemy.x - tileSize / 2
      val y = enemy.y - tileSize / 2
      val bossX = enemy.x - bossSize / 2
      val bossY = enemy.y - bossSize / 2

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

          // Draws the ice cream freezing effect range
          drawRange(enemy.x, enemy.y, Color.rgb(130, 200, 255, 0.3), Color.rgb(130, 200, 255, 0.5), range)
          graphics.drawImage(IceCream.frames(enemy.currentAnimFrame), x, y, size, size)
        case BossDoughnut =>
          graphics.drawImage(Doughnut.frames(enemy.currentAnimFrame), bossX, bossY, bossSize, bossSize)

      // Draws slowing effect (piping)
      if enemy.isSlowed then
        enemy.enemyType match
          case BossDoughnut =>
            graphics.drawImage(pipingFrames(enemy.currentAnimFrame), bossX, bossY + 15, bossSize, size)
          case _ =>
            graphics.drawImage(pipingFrames(enemy.currentAnimFrame), x, y, size, size)
    )

  // Draws a projectile. Also rotates the projectile based on the angle between tower and enemy.
  private def drawProjectile(engine: GameWorld): Unit =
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

  // Draws the enemy death effect
  private def drawDeath(engine: GameWorld) =
    engine.deadEnemies.foreach( enemy =>
      val x = enemy.x - tileSize / 2
      val y = enemy.y - tileSize / 2
      val size = tileSize
      graphics.drawImage(enemy.deathFrames(enemy.deathAnimFrame), x, y, size, size)
    )

  // Draws a single star if the achievement has been gotten.
  private def drawStar(text: String, starX: Double, starY: Double, textX: Double, size: Int, lvlSelect: Boolean, achievementTrue: Boolean) =
    if achievementTrue then
      graphics.drawImage(star, starX, starY, size, size)
      if !lvlSelect then
        graphics.font = Font.font("American Typewriter", FontWeight.Bold, 15.5)
        graphics.fillText(text, textX, starY + size * 1.2)
    else
      graphics.drawImage(starShadow, starX, starY, size, size)

  // Draws stars for different achievements.
  private def drawStars(levels: Array[Level], size: Int, lvlSelect: Boolean) =
    val achievements = Save.load()

    levels.zipWithIndex.foreach( (level, index) =>
      val x = if lvlSelect then level.x + level.thumbnailWidth / 2 else Config.defaultWidth.toDouble / 2
      val y = if lvlSelect then level.y + 170 else Config.defaultHeight.toDouble / 2 - size / 2
      val achievement = achievements.levels.getOrElse(level.id, Achievement())

      val normWin = achievement.normalWin
      val hardWin = achievement.hardWin
      val noSalesWin = achievement.noSales
      val noDamageWin = achievement.noDamage

      graphics.fill = Color.White

      drawStar("Normal Win", x - 2 * size, y, x - 2 * size, size, lvlSelect, normWin)
      drawStar("Hard Win", x - 1 * size, y, x - 1 * size + 10, size, lvlSelect, hardWin)
      drawStar("No Sales", x, y, x + 17, size, lvlSelect, noSalesWin)
      drawStar("No Damage", x + 1 * size, y, x + 1 * size + 10, size, lvlSelect, noDamageWin)
    )

  // Draws the map based on tile type.
  private def drawMap(mapManager: MapManager): Unit =
    mapManager.getTileGrid.foreach(grid =>
      grid.grid.flatten.foreach(tile =>
        val x = tile.col * tileSize
        val y = tile.row * tileSize

        tile.tileType match
          case Obstacle => drawObstacle(tile, x, y, mapManager)
          case Path     => drawPath(tile, x, y, mapManager)
          case _        => graphics.drawImage(grassImage, x, y, tileSize, tileSize)
        )
    )

  // Draws an obstacle based on it's desired shape
  private def drawObstacle(tile: Tile, x: Double, y: Double, mapManager: MapManager): Unit =
    val image: Image = mapManager.getObstacleShape(tile.row, tile.col) match
      case Some(ObstacleShape.TopLeft)     => rockLU
      case Some(ObstacleShape.TopRight)    => rockRU
      case Some(ObstacleShape.BottomLeft)  => rockLD
      case Some(ObstacleShape.BottomRight) => rockRD
      case _                               => rockSingle

    graphics.drawImage(image, x, y, tileSize, tileSize)


  // Draws path tiles based on it's desired shape
  private def drawPath(tile: Tile, x: Double, y: Double, mapManager: MapManager): Unit =
    val image: Image = mapManager.getPathShape(tile.row, tile.col) match
      case Some(PathShape.Horizontal)    => pathHorizontal
      case Some(PathShape.Vertical)      => pathVertical
      case Some(PathShape.TurnLeftUp)    => pathTurnLU
      case Some(PathShape.TurnLeftDown)  => pathTurnLD
      case Some(PathShape.TurnUpRight)   => pathTurnUR
      case Some(PathShape.TurnDownRight) => pathTurnDR
      case Some(PathShape.EndUp)         => pathEndU
      case Some(PathShape.EndDown)       => pathEndD
      case Some(PathShape.EndLeft)       => pathEndL
      case Some(PathShape.EndRight)      => pathEndR
      case _                             => pathHorizontal

    graphics.drawImage(image, x, y, tileSize, tileSize)