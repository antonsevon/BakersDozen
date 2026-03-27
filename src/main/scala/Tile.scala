import TileType.Grass

enum TileType:
  case Grass
  case Path
  case Obstacle

class Tile(val row: Int, val col: Int, var tileType: TileType, private var obstacle: Boolean = false):

  var tileSize = 32 // pixels
  var objectOrigin: Option[(Int, Int)] = None // The origin (top-left corner) of a large obstacle

  // Checks if the obstacle is part of a larger 2x2 obstacle
  def isPartOfLargeObstacle: Boolean = objectOrigin.isDefined

  // Checks if the tile is buildable TODO: Entä tornit?
  def buildable(): Boolean = tileType == TileType.Grass && !obstacle
  
  def placeTower(tower: Tower) = // TODO: Place tower method
    ???

  // Checks if the tile has an obstacle on it
  def hasObstacle(): Boolean = obstacle || tileType == TileType.Obstacle

  // Places an obstacle and toggles obstacle to true and tile type to an obstacle
  def placeObstacle(): Unit = 
    obstacle = true
    tileType = TileType.Obstacle

  // Removes an obstacle from the map and toggles obstacle to false, tile type to grass and object origin to none
  def removeObstacle(): Unit = 
    obstacle = false
    tileType = TileType.Grass
    objectOrigin = None

  // Checks if the tile is a path tile
  def isPath() = tileType == TileType.Path

  // Returns the center of the tile
  def worldPos(): (Double, Double) = 
    (row * tileSize + tileSize / 2,
     col * tileSize + tileSize / 2)