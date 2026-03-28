class BuildMenu:
  var isOpen: Boolean = false
  var x: Double = 0
  var y: Double = 0
  var activeTile: Option[Tile] = None
  
  val buttonSize: Double = 40
  val menuWidth: Double = 100
  val menuHeight: Double = 50
  
  def open(x: Double, y: Double, tile: Tile) =
    this.x = x
    this.y = y - 60 
    this.activeTile = Some(tile)
    this.isOpen = true
    

  def close() =
    isOpen = false
    activeTile = None
    
    