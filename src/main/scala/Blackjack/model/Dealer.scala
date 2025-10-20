package Blackjack.model

import scalafx.animation.TranslateTransition
import scalafx.scene.image.{Image, ImageView}
import scalafx.util.Duration
import scala.collection.mutable.ListBuffer

class Dealer extends GameParticipant {

  def play(deck: Deck): Unit = {
    while (handTotal < 17) {
      hit(deck)
    }
  }

  def handleDealerTurn(deck: Deck): (ListBuffer[Card], Int) = {
    play(deck)
    (hand, handTotal)
  }

  def translateAndFlipDealerCard(imageView: ImageView, initialImage: String, finalImage: String, offsetX: Int): Unit = {
    // Set the initial image
    imageView.image = new Image(initialImage)

    // Create and configure the translation transition
    val translateTransition = new TranslateTransition(Duration(450), imageView) {
      byX = -350 + (-offsetX)
      byY = 50
    }
    translateTransition.play()
    rotateCard(imageView, initialImage, finalImage)

  }


}