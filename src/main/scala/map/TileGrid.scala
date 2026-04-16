package map

import map.{Tile, TileType}

class TileGrid(val rows: Int, val cols: Int):

  private val grid = Array.ofDim[Tile](rows, cols)

  // Sets the all the tiles to be grass tiles by default
  def initialize(defaultType: TileType = TileType.Grass): Unit =
    for
      row <- 0 until rows
      col <- 0 until cols
    do
      grid(row)(col) = Tile(row, col, defaultType)

  // Checks if we're inside the map (tileGrid)
  def isInside(row: Int, col: Int): Boolean =
    row >= 0 && row < rows && col >= 0 && col < cols

  // Tän vois vaa laittaa tile luokkaan
  /*
  // Sets an individual tile to some tile
  def setTile(row: Int, col: Int, tile: Tile): Unit =
    if isInside(row, col) then
      grid(row)(col) = tile */ 

  // Gets the tile at a row and grid
  def getTileAt(row: Int, col: Int): Option[Tile] =
    if isInside(row, col) then Some(grid(row)(col))
    else None

  // Gets the tile at pixel (x, y)
  def getTileAtPixel(x: Double, y: Double, tileSize: Int): Option[Tile] =
    val col = (x / tileSize).toInt
    val row = (y / tileSize).toInt
    getTileAt(row, col)

  // Flattens each tile in a grid
  def foreachTile(t: Tile => Unit): Unit =
    grid.flatten.foreach(t)