import TileType.Grass
import TowerType.{SprinkleGun, TestTower}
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

    val tileSize = 32

    val player = Player()

    val waveManager = new WaveManager()
    var currentWave = 0

    val buildMenu = BuildMenu()

    val mapManager = new MapManager(tileSize)
    mapManager.loadMap(getClass.getResource("/levels/test.json").getPath, waveManager)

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
    val delayBetweenEnemy = 120 // The amount of delay between spawning, should maybe vary according to wave?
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

    def updatePlayer() =
      enemies.foreach( enemy =>
        if enemy.atGoal then
          player.takeDamage()
      )
      hpLabel.text = s"HP: ${player.HP}"
      moneyLabel.text = s"Money: ${player.money}"

    // For spawning enemies
    def spawnEnemies() =
      if currentWave < waveManager.waveAmount then
        if spawnedEnemies < enemyCount then
          framesSinceLastSpawn += 1 // Adds one to the counter

          // Spawns the enemies according to the delay set
          if framesSinceLastSpawn == delayBetweenEnemy then
            enemies += Doughnut(mapManager.getWaypointsWorld) // TODO: Match enemy type in wavemanager and add data to json
            spawnedEnemies += 1 // Marks the enmy as spawned
            framesSinceLastSpawn = 0 // Resets the counter
        else
          framesSinceLastWave += 1
          if framesSinceLastWave == delayBetweenWave then
            spawnedEnemies = 0
            framesSinceLastWave = 0
            waveManager.waveIndex += 1
            currentWave += 1

    val menuBar = new HBox {
      spacing = 20
      padding = Insets(10)
      style = "-fx-background-color: #333; -fx-text-fill: white;"
      children = Seq(hpLabel, moneyLabel)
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
          val mouseX = m.getX
          val mouseY = m.getY

          if buildMenu.isOpen then
            val menuWidth = buildMenu.towerOptions.size * (buildMenu.buttonSize + buildMenu.padding)

            val insideMenu: Boolean =
              mouseX >= buildMenu.x && mouseX <= buildMenu.x + menuWidth &&
                mouseY >= buildMenu.y && mouseY <= buildMenu.y + buildMenu.buttonSize

            if insideMenu then
              val relativeX = mouseX - buildMenu.x
              val clickedIndex = (relativeX / (buildMenu.buttonSize + buildMenu.padding)).toInt

              if clickedIndex >= 0 && clickedIndex < buildMenu.towerOptions.size then
                val selectedTower = buildMenu.towerOptions(clickedIndex)

                if player.money >= selectedTower.cost then
                  buildMenu.activeTile.foreach( tile =>
                    val centerX = tile.col * tileSize + tileSize / 2.0 // teeppä tähä oma metodi
                    val centerY = tile.row * tileSize + tileSize / 2.0

                    val newTower = selectedTower match
                      case SprinkleGun => new SprinkleGun(centerX, centerY)
                      case TestTower => new TestTower(centerX, centerY)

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

      spawnEnemies()

      // updateProjectiles()

      enemies.foreach( _.update() )
      
      towers.foreach( _.update(enemies.toSeq) )

      updatePlayer()

      enemies = enemies.filter( enemy => enemy.isAlive && !enemy.atGoal )

      // Here to fix a bug where the first two projectiles don't despawn. Fix in post
      projectiles = projectiles.filter( projectile => !projectile.atGoal )

      val allProjectiles = towers.flatMap(_.activeProjectiles)
      renderer.render(enemies.toSeq, towers.toSeq, allProjectiles.toSeq, buildMenu)
    )

    timer.start()

  end start

end Main