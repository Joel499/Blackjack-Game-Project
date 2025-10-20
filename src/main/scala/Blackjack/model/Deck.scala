package Blackjack.model

import scala.util.Random
import java.io.InputStream

class Deck {
  private val suits = List("hearts", "diamonds", "clubs", "spades")
  private val ranks =  List("2","3","4","5","6","7","8","9","10","jack","queen","king","ace")

  // Create a deck of cards
  private val cards = for {
    suit <- suits
    rank <- ranks
  } yield {
    val path = s"/Images/Card/${rank}_of_${suit}.png"
    val imageStream: InputStream = getClass.getResourceAsStream(path)
    if (imageStream == null) {
      println(s"Image not found: $path")
    } else {
      println(s"Image found: $path")
      imageStream.close()
    }
    Card(suit, rank, path)
  }

  private var deck = Random.shuffle(cards)

  // Method for dealing a card
  def dealCard(): Option[Card] = {
    if (deck.nonEmpty) {
      val card = deck.head
      deck = deck.tail
      Some(card)
    } else {
      None
    }
  }

  // Method to shuffle the deck
  def shuffle(): Unit = {
    deck = Random.shuffle(cards)
  }
}
