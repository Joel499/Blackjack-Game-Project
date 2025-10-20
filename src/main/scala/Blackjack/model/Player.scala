package Blackjack.model

import Blackjack.util.Database
import scalafx.animation.TranslateTransition
import scalafx.beans.property.{ IntegerProperty,StringProperty}
import scalafx.scene.image.{Image, ImageView}
import scalafx.util.Duration
import scalikejdbc.{DB, scalikejdbcSQLInterpolationImplicitDef}
import scala.util.Try

class Player extends GameParticipant() {

  val money: IntegerProperty = new IntegerProperty(this, "money", 5000)
  var hasWon: Boolean = false // This flag indicates if the player has already won
  val name = new StringProperty(this, "name", "Player")
  val handsPlayed: IntegerProperty = new IntegerProperty(this, "handsPlayed", 0)
  private var icon: Option[ImageView] = None
  val rank: IntegerProperty = new IntegerProperty(this, "rank", 0)
  var betAmount: IntegerProperty = new IntegerProperty(this, "betAmount", 0)


  def this(playerName: String, initialMoney: Int) = {
    this()
    this.name.value = playerName
    this.money.value = initialMoney
  }

  // Method to set the icon for the player
  def setIcon(selectedIcon: ImageView): Unit = {
    this.icon = Some(selectedIcon)
  }

  // Method to get the player's icon
  def getIcon: Option[ImageView] = {
    icon
  }
  
  def placeBet(amount: Integer): Boolean = {
    if (amount < money.value) {
      money.value -= amount
      betAmount.value = amount
      true
    } else {
      false
    }
  }

  def addWinnings(amount: Integer): Unit = {
    money.value += amount
  }

  def translateAndFlipPlayerCard(imageView: ImageView, initialImage: String, finalImage: String, X: Int, Y: Int, OffsetX: Int): Unit = {
    imageView.image = new Image(initialImage)

    val translateTransition = new TranslateTransition(Duration(450), imageView) {
      byX = X + (-OffsetX) // - 270
      byY = Y // 210
    }

    translateTransition.play()
    rotateCard(imageView: ImageView, initialImage: String, finalImage: String)


  }

  def doubleDown(betAmount: Double): Boolean = {
    if (betAmount * 2 <= money.value) {
      money.value -= betAmount

      true
    } else {
      false
    }
  }

  def savePlayer(player: Player): Try[Int] = {
    if (!isPlayerExist(player)) {
      Try(DB autoCommit { implicit session =>
        sql"""
        INSERT INTO player (name, money, handsPlayed) VALUES
        (${player.name.value}, ${player.money.value}, ${player.handsPlayed.value})
      """.update.apply()
      }).recover {
        case e: Exception =>
          e.printStackTrace()
          0
      }
    } else {
      Try(DB autoCommit { implicit session =>
        sql"""
        UPDATE player
        SET money = ${player.money.value}, handsPlayed = ${player.handsPlayed.value}
        WHERE name = ${player.name.value}
      """.update.apply()
      })
    }
  }

  private def isPlayerExist(player: Player): Boolean = {
    DB readOnly { implicit session =>
      sql"""
    SELECT 1 FROM player WHERE name = ${player.name.value}
    """.map(_.int(1)).single.apply()
    } match {
      case Some(_) => true
      case None => false
    }
  }
}

object Player extends Database {
  def initializeTable(): Unit = {
    DB autoCommit { implicit session =>
      sql"""
        CREATE TABLE player (
          name VARCHAR(64),
          money INT,
          handsPlayed INT
        )
      """.execute.apply()
    }
  }
}













