import scala.io.Source
import ujson.*

import scala.collection.mutable.ListBuffer

// Enum for different path shapes. Used for correct sprite loading
enum PathShape:
  case EndUp, EndDown, EndLeft, EndRight
  case Horizontal, Vertical, TurnLeftUp, TurnLeftDown, TurnUpRight, TurnDownRight

// Enum for different obstacle shapes. Used for correct sprite loading
enum ObstacleShape:
  case TopLeft, TopRight, BottomLeft, BottomRight
  case Single

class MapManager(val tileSize: Int):

  private var tileGrid: Option[TileGrid] = None
  private var waypoints: Vector[(Int, Int)] = Vector.empty
  private var enemyCount: Int = 0
  
  def width = tileGrid.map( _.cols ).getOrElse(0)
  
  def heigth = tileGrid.map( _.rows ).getOrElse(0)
  
  // Gets the shape of an obstacle. Used for correct sprite loading
  def getObstacleShape(row: Int, col: Int): Option[ObstacleShape] =
    for {
      grid <- tileGrid
      tile <- grid.getTileAt(row, col)
      (origRow, origCol) <- tile.objectOrigin
    } yield
      val rowOffset = row - origRow
      val colOffset = col - origCol

      // Checks if the tile is the origin of an object or a neighbor by offset
      (rowOffset, colOffset) match
        case (0, 0) => ObstacleShape.TopLeft
        case (0, 1) => ObstacleShape.TopRight
        case (1, 0) => ObstacleShape.BottomLeft
        case (1, 1) => ObstacleShape.BottomRight
        case _      => ObstacleShape.Single

  // Gets the shape of the path tile
  def getPathShape(row: Int, col: Int): Option[PathShape] =
    tileGrid.flatMap( grid =>
      grid.getTileAt(row, col).filter( _.tileType == TileType.Path).map( _ =>

        // Checks if the tile is a path tile
        def isPath(row: Int, col: Int): Boolean = grid.getTileAt(row, col).exists(_.tileType == TileType.Path)

        // Checks if the tile's neighbors (up, down, left, right) are also tiles
        val up    = isPath(row - 1, col)
        val down  = isPath(row + 1, col)
        val left  = isPath(row, col - 1)
        val right = isPath(row, col + 1)

        // Counts the amount of neighbors
        val count = List(up, down, left, right).count( _ == true )

        // Defines the path shape by neighbors
        count match
          case 1 =>
            if down then PathShape.EndUp
            else if up then PathShape.EndDown
            else if right then PathShape.EndLeft
            else PathShape.EndRight
          case 2 =>
            if left && right then PathShape.Horizontal
            else if up && down then PathShape.Vertical
            else if left && up then PathShape.TurnLeftUp
            else if left && down then PathShape.TurnLeftDown
            else if right && up then PathShape.TurnUpRight
            else PathShape.TurnDownRight
          case _ => PathShape.Horizontal
      )
    )

  // Loads the map from json file
  def loadMap(filename: String, waveManager: WaveManager): Unit =
    val raw = Source.fromFile(filename).mkString
    val json = ujson.read(raw)
    
    val rows = json("rows").num.toInt
    val cols = json("cols").num.toInt
    val layout = json("layout").arr.map(_.str)

    // Initializes the grid with the default tiles
    val grid = TileGrid(rows, cols)
    grid.initialize()

    // Sanity check
    for
      row <- 0 until rows
      col <- 0 until cols
    do
      if (layout(row).length != cols) throw new Exception(s"Row $row is the wrong length!")

      // Sets the tile types according to instructions from layout
      val char = layout(row)(col)
      grid.getTileAt(row, col).foreach( tile =>
        if tile.tileType == TileType.Grass then
          char match
            case '-' => tile.tileType = TileType.Grass // Teeppä tähän oma metodi setTile viel tile luokkaan
            case '#' => tile.tileType = TileType.Path
            case 'O' => tile.tileType = TileType.Obstacle
            case 'B' => spawnLargeObstacle(row, col, grid)
            case _   => tile.tileType = TileType.Grass
      )

    waypoints = json("path").arr.map( wp =>
      (wp(0).num.toInt, wp(1).num.toInt) ).toVector

    waveManager.loadWave(filename)

    enemyCount = waveManager.enemyCount

    tileGrid = Some(grid)
    

  def getEnemyCount = enemyCount

  def getTileGrid: Option[TileGrid] = tileGrid

  def getWaypoints = waypoints

  // Gets the waypoint locations (centre of tile)
  def getWaypointsWorld: Vector[(Double, Double)] = // Gets the waypoints as tiles
    waypoints.map( (col, row) =>
      (col * tileSize + tileSize / 2.0,
      row * tileSize + tileSize / 2.0)
    )
    
  // Gets the tile pixel. For mouse handeling
  def getTileAtPixel(x: Double, y: Double): Option[Tile] =
    tileGrid.flatMap(_.getTileAtPixel(x, y, tileSize))

  // Spawns an obstacle to the map
  def spawnObstacle(row: Int, col: Int): Boolean =
    tileGrid match
      case Some(grid) =>
        grid.getTileAt(row, col) match
          case Some(tile) if tile.tileType == TileType.Grass =>
            tile.placeObstacle()
            true
          case _ => false
      case None => false

  // Spawns a larger 2x2 obstacle
  def spawnLargeObstacle(startRow: Int, startCol: Int, grid: TileGrid) =
    val coords = for {
      r <- startRow to (startRow + 1)
      c <- startCol to (startCol + 1)
    } yield (r, c)

    // Checks if we can place on this tile
    val canPlace = coords.forall { (r, c) =>
      grid.getTileAt(r, c).exists(_.tileType == TileType.Grass)
    }

    if canPlace then
      coords.foreach { (r, c) =>
        grid.getTileAt(r, c).foreach { tile =>
          tile.tileType = TileType.Obstacle
          tile.objectOrigin = Some((startRow, startCol))
        }
      }
      true
    else false

  // Destroys an obstacle
  def destroyObstacle(row: Int, col: Int): Boolean =
    tileGrid match
      case Some(grid) =>
        grid.getTileAt(row, col) match
          case Some(tile) if tile.hasObstacle =>
            tile.removeObstacle()
            true
          case _ => false
      case None => false