package map

import engine.GameWorld
import entities.towers.Tower
import map.TileType.Grass
import utilities.*

enum TileType:
  case Grass
  case Path
  case Obstacle
  case Tower
  case Barrier

class Tile(val row: Int, val col: Int, var tileType: TileType, private var buildable: Boolean = true):

  var tileSize = Config.tileSize // pixels
  var objectOrigin: Option[(Int, Int)] = None // The origin (top-left corner) of a large obstacle
  val x = col * tileSize
  val y = row * tileSize
  
  // Animation vars
  var frameClock = 0
  var currentAnimFrame = 0
  val animationSpeed = 15
  
  // Sets a tile to the desired type
  def setTile(tileType: TileType) = this.tileType = tileType
  
  // Updates the tile selection animation if frame clock >= the animation speed
  def updateAnimation() = 
    frameClock += 1
    if frameClock >= animationSpeed then
      frameClock = 0
      currentAnimFrame = (currentAnimFrame + 1) % 3
  
  // Places a tower on this tile if the tile is buildable
  def placeTower(tower: Tower) =
    if buildable then
      buildable = false
      tileType = TileType.Tower
  
  // Clears the tile by setting its type to grass and buildable to true.
  def clearTile() =
    tileType = Grass
    buildable = true

  // Places an obstacle and toggles obstacle to true and tile type to an obstacle
  def placeObstacle(): Unit = 
    buildable = false
    tileType = TileType.Obstacle

  def getTower(engine: GameWorld): Option[Tower] =
    engine.towers.find( tower =>
      tower.col == this.col && tower.row == this.row
    )