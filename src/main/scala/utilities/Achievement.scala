package utilities

import upickle.default.*

case class Achievement(normalWin: Boolean = false, hardWin: Boolean = false, noSales: Boolean = false, noDamage: Boolean = false)
  
object Achievement: 
  implicit val readWriter: ReadWriter[Achievement] = macroRW
  
case class SaveData(val levels: Map[Int, Achievement])

object SaveData:
  implicit val readWriter: ReadWriter[SaveData] = macroRW

