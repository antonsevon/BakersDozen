package utilities

import upickle.default.*

case class Achievement(normalWin: Boolean = false, hardWin: Boolean = false, noSales: Boolean = false, noDamage: Boolean = false)
  // Created with help from https://medium.com/@umanium/reading-and-writing-json-string-with-upickle-on-scala-3-b9b029e8efa2
object Achievement: 
  implicit val readWriter: ReadWriter[Achievement] = macroRW
  
case class SaveData(val levels: Map[Int, Achievement])

object SaveData:
  implicit val readWriter: ReadWriter[SaveData] = macroRW

