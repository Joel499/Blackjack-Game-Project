package Blackjack.model

import scalafx.animation.{RotateTransition, TranslateTransition}
import scalafx.geometry.Point3D
import scalafx.scene.image.{Image, ImageView}
import scalafx.util.Duration

import scala.collection.mutable.ListBuffer

abstract class GameParticipant {

  val hand: ListBuffer[Card] = ListBuffer()

  def addCard(card:Card): Unit = {
      hand += card
    }

  def handTotal: Int = {

    var total = 0
    var aces = 0

    for (card <-hand){
      card.rank match{
        case "ace" => aces += 1
        case "2" => total += 2
        case "3" => total += 3
        case "4" => total += 4
        case "5" => total += 5
        case "6" => total += 6
        case "7" => total += 7
        case "8" => total += 8
        case "9" => total += 9
        case "10" | "jack" | "queen" | "king" => total += 10
      }
    }


    for (_ <- 0 until aces){
      if (total + 11 <= 21) total += 11 else total += 1
    }

    total
  }

  def hit(deck:Deck): Card = {
    val card =  deck.dealCard().get
    addCard(card)
    card
  }


  def rotateCard(imageView: ImageView, initialImage: String, finalImage: String): Unit = {
    // Set the initial image
    imageView.image = new Image(initialImage)

    // Create and configure the rotation transitions
    val rotateTransition1 = new RotateTransition(Duration(150), imageView) {
      axis = new Point3D(0, 1, 0)
      fromAngle = 180
      toAngle = 270
    }

    val rotateTransition2 = new RotateTransition(Duration(150), imageView) {
      axis = new Point3D(0, 1, 0)
      fromAngle = 270
      toAngle = 360
    }

    // Handle image update and start the second rotation after the first one completes
    rotateTransition1.setOnFinished { _ =>
      imageView.image = new Image(finalImage)
      rotateTransition2.play()
    }

    // Start both transitions
    rotateTransition1.play()

  }


  // Method for clearing currentPlayer hands
  def clearHand(): Unit = {
    hand.clear()
  }





}

