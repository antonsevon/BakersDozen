package engine

import engine.GameWorld
import entities.Enemy
import entities.EnemyType.*
import entities.projectiles.ProjectileType.*
import entities.towers.{EggTimer, Tower}
import entities.towers.TowerType.*
import map.TileType.Path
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
        gameEngine.foreach(engine =>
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
        )

  // Converts mouse coordinates into game coordinates and returns those as an (x, y) pair
  def screenToGame(screenX: Double, screenY: Double, targetW: Double, targetH: Double): (Double, Double) =
    val scale = Math.min(canvas.width.value / targetW, canvas.height.value / targetH)
    val offsetX = (canvas.width.value - (targetW * scale)) / 2
    val offsetY = (canvas.height.value - (targetH * scale)) / 2
    ( (screenX - offsetX) / scale, (screenY - offsetY) / scale )

  // Clears the map
  private def clear(): Unit =
    graphics.setTransform(1, 0, 0, 1, 0, 0)
    graphics.setFill(Color.Black)
    graphics.fillRect(0, 0, canvas.width.value, canvas.height.value)

  // Draws the level selection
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
    val centerX = Config.centerX
    val centerY = Config.centerY

    // Panel
    val panelX = centerX - Config.panelW / 2
    val panelY = centerY - Config.panelH / 2

    graphics.drawImage(basicPanel, panelX, panelY)

    // Label
    val winLabelX = centerX - Config.winLabelW / 2
    val winLabelY = centerY - Config.winLabelH / 2 - 130

    graphics.drawImage(winLabel, winLabelX, winLabelY)

    // Buttons
    val levelsX = centerX - Config.levelsLabelW / 2
    val levelsY = centerY - Config.levelsLabelH / 2 - 130 + Config.labelSpacing * 3.5

    graphics.drawImage(levelsLabel, levelsX, levelsY)

    // Stars
    drawStars(Array(engine.level), 100, false)

  // Draws the loss menu
  private def drawLoseMenu() =
    val centerX = Config.centerX
    val centerY = Config.centerY

    // Panel
    val panelX = centerX - Config.panelW / 2
    val panelY = centerY - Config.panelH / 2

    graphics.drawImage(basicPanel, panelX, panelY)

    // Label
    val loseLabelX = centerX - Config.lostLabelW / 2
    val loseLabelY = centerY - Config.lostLabelH / 2 - 130

    graphics.drawImage(loseLabel, loseLabelX, loseLabelY)

    // Buttons
    val restartX = centerX - Config.restartLabelW / 2
    val restartY = centerY - Config.restartLabelH / 2 - 130 + Config.labelSpacing * 1.5
    val levelsX = centerX - Config.levelsLabelW / 2
    val levelsY = restartY + Config.labelSpacing

    graphics.drawImage(restartLabel, restartX, restartY)
    graphics.drawImage(levelsLabel, levelsX, levelsY)

  // Draws the pause menu
  private def drawPauseMenu() =
    val centerX = Config.centerX
    val centerY = Config.centerY

    // Panel
    val panelX = centerX - Config.panelW / 2
    val panelY = centerY - Config.panelH / 2

    graphics.drawImage(basicPanel, panelX, panelY)

    // Label
    val pauseX = centerX - Config.pauseLabelW / 2
    val pauseY = centerY - Config.pauseLabelH / 2 - 130

    graphics.drawImage(pauseLabel, pauseX, pauseY)

    // Buttons
    val resumeX = centerX - Config.resumeLabelW / 2
    val resumeY = centerY - Config.restartLabelH / 2 - 130 + Config.labelSpacing * 1.5
    val restartX = centerX - Config.restartLabelW / 2
    val restartY = resumeY + Config.labelSpacing
    val quitX = centerX - Config.quitLabelW / 2
    val quitY = restartY + Config.labelSpacing

    graphics.drawImage(resumeLabel, resumeX, resumeY )
    graphics.drawImage(restartLabel, restartX, restartY)
    graphics.drawImage(quitLabel, quitX, quitY)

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
    val centerX = Config.centerX
    val centerY = Config.centerY

    // Panel
    val panelX = centerX - Config.panelW / 2
    val panelY = centerY - Config.panelH / 2

    graphics.drawImage(basicPanel, panelX, panelY)

    // Label
    val difficultyX = centerX - Config.difficultyLabelW / 2
    val difficultyY = centerY - Config.difficultyLabelH / 2 - 130

    graphics.drawImage(difficultyLabel, difficultyX, difficultyY)

    // Buttons
    val normalX = centerX - Config.easyLabelW / 2
    val normalY = centerY - Config.easyLabelH / 2 - 130 + Config.labelSpacing * 1.5
    val hardX = centerX - Config.hardLabelW / 2
    val hardY = normalY + Config.labelSpacing

    graphics.drawImage(mediumRoast, normalX, normalY )
    graphics.drawImage(burnt, hardX, hardY)

  // Draws a tower menu
  private def drawTowerMenu(menu: TowerMenu, engine: GameWorld) =
    if menu.isOpen then
      val upgradeCost = menu.activeTower.map( _.upgradeCost ).getOrElse(0)
      val sellValue = menu.activeTower.map( _.sellValue() ).getOrElse(0)
      val range = menu.activeTower.map( _.range ).getOrElse(0.0) * 2

      val yOffset = 0
      val imagePadding = 10

      // Range indicator
      graphics.fill = Color.rgb(0, 255, 10, 0.3)
      val offsetX = menu.centerX - range / 2
      val offsetY = menu.centerY - range / 2
      graphics.fillOval(offsetX, offsetY, range, range)
      graphics.stroke = Color.rgb(0, 255, 10, 0.5)
      graphics.lineWidth = 5
      graphics.strokeOval(offsetX, offsetY, range, range)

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

    // Pause and play
    val buttonX = Config.defaultWidth - Config.tileSize * 2

    if engine.isPaused then graphics.drawImage(playButton, buttonX, 0) else graphics.drawImage(pauseButton, buttonX, 0)

  // Draws the tile select at selected tile
  private def drawTileSelect(buildMenu: BuildMenu) =
    if buildMenu.activeTile.isDefined then // TODO: Make own method
      buildMenu.activeTile.foreach( tile =>
        tile.updateAnimation()
        val selectFrames = Array(selectedTile1, selectedTile2, selectedTile3, selectedTile4)
        val frame = selectFrames(tile.currentAnimFrame)
        graphics.drawImage(frame, tile.x, tile.y, tileSize, tileSize)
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

  // Draws an enemy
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
          val offsetX = enemy.x - range / 2
          val offsetY = enemy.y - range / 2
          graphics.fill = Color.rgb(130, 200, 255, 0.3)
          graphics.fillOval(offsetX, offsetY, range, range)
          graphics.drawImage(IceCream.frames(enemy.currentAnimFrame), x, y, size, size)
        case BossDoughnut =>
          graphics.drawImage(Doughnut.frames(enemy.currentAnimFrame), bossX, bossY, bossSize, bossSize)

      if enemy.isSlowed then
        enemy.enemyType match
          case BossDoughnut =>
            graphics.drawImage(pipingFrames(enemy.currentAnimFrame), bossX, bossY + 15, bossSize, size)
          case _ =>
            graphics.drawImage(pipingFrames(enemy.currentAnimFrame), x, y, size, size)
    )

  // Draws a projectile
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

  // Draws stars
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

      if normWin then
        graphics.drawImage(star, x - 2 * size, y, size, size)
        if !lvlSelect then
          graphics.font = Font.font("American Typewriter", FontWeight.Bold, 15.5)
          graphics.fillText("Normal Win", x - 2 * size, y + size * 1.2)
      else
        graphics.drawImage(starShadow, x - 2 * size, y, size, size)

      if hardWin then
        graphics.drawImage(star, x - 1 * size, y, size, size)
        if !lvlSelect then
          graphics.font = Font.font("American Typewriter", FontWeight.Bold, 15.5)
          graphics.fillText("Hard Win", x - 1 * size + 10, y + size * 1.2)
      else
        graphics.drawImage(starShadow, x - 1 * size, y, size, size)

      if noSalesWin then
        graphics.drawImage(star, x, y, size, size)
        if !lvlSelect then
          graphics.font = Font.font("American Typewriter", FontWeight.Bold, 15.5)
          graphics.fillText("No Sales", x + 17, y + size * 1.2)
      else
        graphics.drawImage(starShadow, x, y, size, size)

      if noDamageWin then
        graphics.drawImage(star, x + 1 * size, y, size, size)
        if !lvlSelect then
          graphics.font = Font.font("American Typewriter", FontWeight.Bold, 15.5)
          graphics.fillText("No Damage", x + 1 * size + 10, y + size * 1.2)
      else
        graphics.drawImage(starShadow, x + 1 * size, y, size, size)
    )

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