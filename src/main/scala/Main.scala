import TileType.Grass
import TowerType.{SprinkleGun, PipingBag}
import scalafx.Includes.*
import scalafx.animation.AnimationTimer
import scalafx.application.JFXApp3
import scalafx.geometry.Insets
import scalafx.scene.Scene
import scalafx.scene.image.{Image, ImageView}
import scalafx.scene.input.MouseEvent
import scalafx.scene.layout.{BorderPane, HBox, Pane, VBox}
import scalafx.scene.control.*

import scala.collection.mutable.Buffer
import scalafx.scene.paint.Color.*
import scalafx.scene.shape.Rectangle

object Main extends JFXApp3:

  def start() =

    var isPaused = false

    val jsonPath = getClass.getResource("/levels/test.json").getPath

    val tileSize = 64

    val player = Player()

    val waveManager = new WaveManager()

    val buildMenu = BuildMenu()

    val mapManager = new MapManager(tileSize)
    mapManager.loadMap(jsonPath, waveManager)

    // Tower stuff
    var towers = Buffer[Tower]()

    // Projectile stuff
    var projectiles = Buffer[Projectile]()

    // Enemy stuff
    var enemies = Buffer[Enemy]()
    val spawnPos = mapManager.getWaypoints.head
    var spawnedEnemies = 0
    var framesSinceLastSpawn = 0
    var framesSinceLastWave = 0
    val delayBetweenWave = 8 * 60 // seconds * fps
    val enemyCount = mapManager.getEnemyCount

    val renderer = new Renderer(mapManager, tileSize)

    def updateProjectiles() =
      towers.foreach( tower =>
        tower.activeProjectiles.foreach( projectile =>
          projectiles += projectile
        )
      )

    val hpLabel = new Label(s"HP: ${player.HP}") {
      style = "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;"
    }
    val moneyLabel = new Label(s"Money: ${player.money}") {
      style = "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;"
    }

    val waveLabel = new Label(s"Wave: ${waveManager.waveIndex + 1} / ${waveManager.waveAmount}") {
      style = "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;"
    }

    def updatePlayer() =
      enemies.foreach( enemy =>
        if !enemy.isAlive then player.getMoney(enemy)
        else if enemy.atGoal then player.takeDamage()
      )

      hpLabel.text = s"HP: ${player.HP}"
      moneyLabel.text = s"Money: ${player.money}"
      waveLabel.text = s"Wave: ${waveManager.waveIndex + 1} / ${waveManager.waveAmount}"

    // For spawning enemies
    def spawnEnemies() =
      if waveManager.waveIndex < waveManager.waveAmount then
        if spawnedEnemies < waveManager.enemyCount then
          framesSinceLastSpawn += 1 // Adds one to the counter

          // Spawns the enemies according to the delay set
          if framesSinceLastSpawn >= waveManager.delayBetweenEnemy then
            waveManager.currentEnemy.foreach {
              case EnemyType.Doughnut => enemies += Doughnut(mapManager.getWaypointsWorld)
              case EnemyType.TestEnemy => enemies += TestEnemy(mapManager.getWaypointsWorld)
            }
            spawnedEnemies += 1 // Marks the enemy as spawned
            framesSinceLastSpawn = 0 // Resets the counter
        else if enemies.isEmpty then
          framesSinceLastWave += 1

          if framesSinceLastWave >= delayBetweenWave && waveManager.waveIndex < waveManager.waveAmount - 1 then
            waveManager.waveIndex += 1

            if waveManager.waveIndex < waveManager.waveAmount then
              waveManager.loadWave(jsonPath)
              spawnedEnemies = 0
              framesSinceLastWave = 0

    // Pause button for pausing the game
    val pauseButton = new Button("Pause") { // TODO: Add images for pause and resume
      onAction = _ => {
        isPaused = !isPaused
        text = if isPaused then "Resume" else "Pause"
      }
    }

    // Menu bar for info and pausing
    val menuBar = new HBox {
      spacing = 20
      padding = Insets(10)
      style = "-fx-background-color: #333; -fx-text-fill: white;"
      children = Seq(hpLabel, moneyLabel, waveLabel, pauseButton)
    }

    val root = new BorderPane {
      top = menuBar
      center = renderer.canvas
    }

    stage = new JFXApp3.PrimaryStage:
      title = "TowerDefense"
      scene = new Scene(root) {

        // Handles mouse clicks
        renderer.canvas.onMouseClicked = (m: scalafx.scene.input.MouseEvent) => {
          if !isPaused && player.isAlive && !waveManager.hasWon then
            val mouseX = m.getX
            val mouseY = m.getY

            if buildMenu.isOpen then
              val menuWidth = buildMenu.towerOptions.size * (buildMenu.buttonSize + buildMenu.padding)

              val insideMenu: Boolean =
                mouseX >= buildMenu.x && mouseX <= buildMenu.x + menuWidth &&
                  mouseY >= buildMenu.y && mouseY <= buildMenu.y + buildMenu.buttonSize

              if insideMenu then
                val relativeX = mouseX - buildMenu.x
                var clickedIndex = 0

                if (buildMenu.buttonSize + buildMenu.padding) > 0 then
                  clickedIndex = (relativeX / (buildMenu.buttonSize + buildMenu.padding)).toInt

                if clickedIndex >= 0 && clickedIndex < buildMenu.towerOptions.size then
                  val selectedTower = buildMenu.towerOptions(clickedIndex)

                  if player.money >= selectedTower.cost then
                    buildMenu.activeTile.foreach( tile =>
                      val centerX = tile.col * tileSize + tileSize / 2.0 // teeppä tähä oma metodi
                      val centerY = tile.row * tileSize + tileSize / 2.0

                      val newTower = selectedTower match
                        case SprinkleGun => new SprinkleGun(centerX, centerY)
                        case PipingBag => new PipingBag(centerX, centerY)

                      towers += newTower
                      tile.placeTower(newTower)
                      player.spendMoney(newTower.cost)
                    )

                buildMenu.close()
              else
                buildMenu.close()
            else
              mapManager.getTileAtPixel(mouseX, mouseY).foreach( tile =>
                if tile.tileType == Grass && !buildMenu.isOpen then
                  buildMenu.open(mouseX, mouseY, tile)
              )
            }
          }

    // Updates the game 60 times a second
    // Calls on the "update" methods
    val timer = AnimationTimer( _ =>
      if !isPaused && player.isAlive && !waveManager.hasWon then
        
        waveManager.hasWon

        spawnEnemies()

        enemies.foreach( _.update() )

        towers.foreach( _.update(enemies.toSeq) )

        updatePlayer()

        enemies = enemies.filter( enemy => enemy.isAlive && !enemy.atGoal )

        // Here to fix a bug where the first two projectiles don't despawn. Fix in post
        projectiles = projectiles.filter( projectile => !projectile.atGoal )

      val allProjectiles = towers.flatMap(_.activeProjectiles)
      renderer.render(enemies.toSeq, towers.toSeq, allProjectiles.toSeq, buildMenu, isPaused, player.isAlive, waveManager.hasWon)
    )

    timer.start()

  end start

end Main