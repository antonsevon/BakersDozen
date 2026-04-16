package map

import engine.GameEngine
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
  
  // Updates the tile selection animation
  def updateAnimation() = 
    frameClock += 1
    if frameClock >= animationSpeed then
      frameClock = 0
      currentAnimFrame = (currentAnimFrame + 1) % 3

  // Checks if the obstacle is part of a larger 2x2 obstacle
  def isPartOfLargeObstacle: Boolean = objectOrigin.isDefined

  // Checks if the tile is buildable
  def isBuildable: Boolean = buildable
  
  // Places a tower on this tile
  def placeTower(tower: Tower) =
    if tileType == Grass then
      buildable = false
      tileType = TileType.Tower
  
  // Clears the tile 
  def clearTile() =
    tileType = Grass
    buildable = true

  // Checks if the tile has an obstacle on it
  def hasObstacle: Boolean = tileType == TileType.Obstacle

  // Places an obstacle and toggles obstacle to true and tile type to an obstacle
  def placeObstacle(): Unit = 
    buildable = false
    tileType = TileType.Obstacle

  // Removes an obstacle from the map and toggles obstacle to false, tile type to grass and object origin to none
  def removeObstacle(): Unit = 
    buildable = true
    tileType = TileType.Grass
    objectOrigin = None
  
  // Places a barrier type tile
  def placeBarrier() =
    buildable = false
    tileType = TileType.Barrier

  // Checks if the tile is a path tile
  def isPath = tileType == TileType.Path

  // Returns the world position of the tile
  def worldPos(): (Double, Double) =
    (row * tileSize + tileSize / 2,
     col * tileSize + tileSize / 2)

  def getTower(engine: GameEngine): Option[Tower] =
    engine.towers.find( tower =>
      tower.col == this.col && tower.row == this.row
    )