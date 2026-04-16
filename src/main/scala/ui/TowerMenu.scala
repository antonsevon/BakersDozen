package ui

import entities.towers.Tower
import utilities.*

class TowerMenu:
  var isOpen: Boolean = false
  var x: Double = 0
  var y: Double = 0
  var centerX: Double = 0
  var centerY: Double = 0
  var activeTower: Option[Tower] = None
  val padding = 10
  var openAbove: Boolean = true
  val buttonSize: Double = 60

  // Checks if the tower can be still updated
  def upgradeAvail = activeTower.forall( _.level < 3 )

  // Opens the menu for the tower
  def open(tower: Tower, openAbove: Boolean) =
    var yOffset = 0.0
    if openAbove then yOffset = - Config.tileSize - Config.tileSize / 1.5
    else yOffset = Config.tileSize / 1.5 + Config.tileSize

    this.x = tower.x - Config.tileSize / 2
    this.y = tower.y - Config.tileSize / 2 + yOffset

    this.centerX = tower.x
    this.centerY = tower.y
    this.openAbove = openAbove
    this.activeTower = Some(tower)
    this.isOpen = true

  // Closes the menu
  def close() =
    isOpen = false
    activeTower = None