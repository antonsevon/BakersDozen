package ui

import entities.towers.TowerType.*
import entities.towers.TowerType
import map.Tile
import utilities.*

class BuildMenu:
  var isOpen: Boolean = false
  var x: Double = 0
  var y: Double = 0
  var activeTile: Option[Tile] = None
  val padding = Config.buildMenuPanelW / 50
  val buttonSize: Double = 60
  val towerOptions: List[TowerType] = List(SprinkleGun, PipingBag, RollingPin, FlourMortar, EggTimer)

  // Opens the buildmenu for the clicked tile
  def open(tile: Tile, openAbove: Boolean, xOffset: Double) =
    var yOffset = 0.0
    
    if openAbove then yOffset = - Config.tileSize - Config.tileSize / 1.5
    else yOffset = Config.tileSize / 1.5 + Config.tileSize

    this.x = tile.x + xOffset
    this.y = tile.y + yOffset
    this.activeTile = Some(tile)
    this.isOpen = true

  // Closes the menu
  def close() =
    isOpen = false
    activeTile = None

