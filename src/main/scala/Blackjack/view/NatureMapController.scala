package Blackjack.view
import Blackjack.MyApp.{player1, player2, player3}
import Blackjack.util.SharedState.{currentPlayerIndex, getCurrentPlayerIndex}
import Blackjack.util.{MusicPlayer, SharedState}
import scalafx.beans.binding.Bindings
import scalafx.scene.control.{Button,Label}
import scalafx.scene.image.{Image, ImageView}
import scalafx.scene.input.{DragEvent, MouseEvent}
import scalafx.scene.layout.Pane
import scalafxml.core.macros.sfxml


@sfxml
class NatureMapController(cardImageView: ImageView,
                          cardImageView1: ImageView,
                          cardImageView2: ImageView,
                          cardImageView3: ImageView,
                          cardImageView4: ImageView,
                          cardImageView5: ImageView,
                          cardImageView6: ImageView,
                          cardImageView7: ImageView,
                          cardImageView8: ImageView,
                          cardImageView9: ImageView,
                          cardImageView10: ImageView,
                          cardImageView11: ImageView,
                          cardImageView12: ImageView,
                          cardImageView13: ImageView,
                          cardImageView14: ImageView,
                          player1Icon: ImageView,
                          player2Icon: ImageView,
                          player3Icon: ImageView,
                          dealerCardImageView: ImageView,
                          dealerCardImageView1: ImageView,
                          dealerCardImageView2: ImageView,
                          dealerCardImageView3: ImageView,
                          dealerCardImageView4: ImageView,
                          bustImage: ImageView,
                          coinsRaining: ImageView,
                          faceDownCard: ImageView,
                          hitButton: Button,
                          standButton: Button,
                          doubleDownButton: Button,
                          runButton: Button,
                          betAmount1: Label,
                          betAmount2: Label,
                          betAmount3: Label,
                          moneyLabel2: Label,
                          chip1: ImageView,
                          chip2: ImageView,
                          chip3: ImageView,
                          chip4: ImageView,
                          chip5: ImageView,
                          player2Chip1: ImageView,
                          player2Chip2: ImageView,
                          player2Chip3: ImageView,
                          player2Chip4: ImageView,
                          player2Chip5: ImageView,
                          player3Chip1: ImageView,
                          player3Chip2: ImageView,
                          player3Chip3: ImageView,
                          player3Chip4: ImageView,
                          player3Chip5: ImageView,
                          chip10: Pane,
                          chip20: Pane,
                          chip30: Pane,
                          chip40: Pane,
                          chip50: Pane,
                          dropper: Pane,
                          standImage: ImageView,
                          hitImage: ImageView,
                          doubleImage: ImageView,
                          runImage: ImageView,
                          player1Arrow: ImageView,
                          player2Arrow: ImageView,
                          player3Arrow: ImageView,
                          val moneyLabelPlayer2: Label,
                          val moneyLabelPlayer3: Label,
                          val natureHit: ImageView,
                          val natureStand: ImageView
                         ) extends MapController (cardImageView,
  cardImageView1,
  cardImageView2,
  cardImageView3,
  cardImageView4,
  cardImageView5,
  cardImageView6,
  cardImageView7,
  cardImageView8,
  cardImageView9,
  cardImageView10,
  cardImageView11,
  cardImageView12,
  cardImageView13,
  cardImageView14,
  player1Icon,
  player2Icon,
  player3Icon,
  dealerCardImageView,
  dealerCardImageView1,
  dealerCardImageView2,
  dealerCardImageView3,
  dealerCardImageView4,
  bustImage,
  coinsRaining,
  faceDownCard,
  hitButton,
  standButton,
  doubleDownButton,
  runButton,
  betAmount1,
  betAmount2,
  betAmount3,
  moneyLabel2,
  chip1,
  chip2,
  chip3,
  chip4,
  chip5,
  player2Chip1,
  player2Chip2,
  player2Chip3,
  player2Chip4,
  player2Chip5,
  player3Chip1,
  player3Chip2,
  player3Chip3,
  player3Chip4,
  player3Chip5,
  chip10,
  chip20,
  chip30,
  chip40,
  chip50,
  dropper,
  standImage,
  hitImage,
  doubleImage,
  runImage,
  player1Arrow,
  player2Arrow,
  player3Arrow
){


  override val faceDownCardPath = "/Images/NatureCardBack.png"

  def updateMoney(): Unit = {
    // Get the current player index
    val currentPlayerIndex = getCurrentPlayerIndex

    currentPlayerIndex match {
      case 0 =>
        moneyLabel2.text <== Bindings.createStringBinding(
          () => f"${player1.name.value}'s Money: ${player1.money.value}",
          player1.money
        )
        moneyLabelPlayer2.visible = false
        moneyLabelPlayer3.visible = false
        moneyLabel2.visible = true

      case 1 =>
        moneyLabelPlayer2.text <== Bindings.createStringBinding(
          () => f"${player2.name.value}'s Money: ${player2.money.value}",
          player2.money
        )
        moneyLabel2.visible = false
        moneyLabelPlayer3.visible = false
        moneyLabelPlayer2.visible = true

      case 2 =>
        moneyLabelPlayer3.text <== Bindings.createStringBinding(
          () => f"${player3.name.value}'s Money: ${player3.money.value}",
          player3.money
        )
        moneyLabel2.visible = false
        moneyLabelPlayer2.visible = false
        moneyLabelPlayer3.visible = true

      case _ =>
        // Handle any unexpected cases
        println("Unexpected player index")
    }
  }

  override def handleDragDetected(event: MouseEvent): Unit = {
    super.handleDragDetected(event)
    // Add Nature specific behavior here
    println("Nature drag detected")
  }

  override def handleDragOver(event: DragEvent): Unit = {
    super.handleDragOver(event)
    // Add Nature specific behavior here
    println("Nature drag over")
  }

  override def handleDragDropped(event: DragEvent): Unit = {
    super.handleDragDropped(event)
    // Add Nature specific behavior here
    println("Nature drag dropped")
  }

  override def handleHitAction(): Unit = {
    currentPlayer.money.value -= 200
    super.handleHitAction()
    hitImage.image = new Image(getClass.getResourceAsStream("/Images/NatureHitImage.gif"))
    hitImage.visible = true // Make the ImageView visible
    // Hide the ImageView after the GIF plays (2000ms delay for a 2-second GIF)
    delayedUpdate(() => hitImage.visible = false, 2500)
    natureHit.image = new Image(getClass.getResourceAsStream("/Images/natureHit.gif"))
    natureHit.visible = true // Make the ImageView visible
    // Hide the ImageView after the GIF plays (2000ms delay for a 2-second GIF)
    delayedUpdate(() => natureHit.visible = false, 2500)

    updateMoney()
    // Add spooky specific hit action logic here
    println("Nature hit action handled")
  }

  override def handleStandAction(): Unit = {
    currentPlayer.money.value += 200
    super.handleStandAction()
    standImage.image = new Image(getClass.getResourceAsStream("/Images/NatureStandImage.gif"))
    standImage.visible = true // Make the ImageView visible
    // Hide the ImageView after the GIF plays (2500ms delay for a 2-second GIF)
    delayedUpdate(() => standImage.visible = false, 2500)
    natureStand.image = new Image(getClass.getResourceAsStream("/Images/natureStand.gif"))
    natureStand.visible = true // Make the ImageView visible
    // Hide the ImageView after the GIF plays (2000ms delay for a 2-second GIF)
    delayedUpdate(() =>  natureStand.visible = false, 2500)

    // Add spooky specific stand action logic here
    println("Nature stand action handled")
    updateMoney()
  }


/*
  override def handleHitAction(): Unit = {
    val playerIndex = getCurrentPlayerIndex

    // Get the current player based on the index
    val currentPlayer = playerIndex match {
      case 0 => player1
      case 1 => player2
      case 2 => player3
      case _ =>
        println("Invalid player index.")
        return
    }

    if (currentPlayer.hasWon) {
      updatePlayerDisplay()
      return
    }

    (currentPlayer, deck) match {
      case (players, Some(deck)) =>
        val card = players.hit(deck)
        hitImage.image = new Image(getClass.getResourceAsStream("/Images/NatureHitImage.gif"))
        hitImage.visible = true // Make the ImageView visible
        // Hide the ImageView after the GIF plays (2000ms delay for a 2-second GIF)
        delayedUpdate(() => hitImage.visible = false, 2500)

        currentPlayer.money.value -= 200
        updateMoney()
        natureHit.image = new Image(getClass.getResourceAsStream("/Images/natureHit.gif"))
        natureHit.visible = true // Make the ImageView visible
        // Hide the ImageView after the GIF plays (2000ms delay for a 2-second GIF)
        delayedUpdate(() => natureHit.visible = false, 2500)

        // Use the correct method to get the card number
        displayPlayerCard(card.imageFile, players.hand.size - 1)

        // To show when hand is 21
        if (players.handTotal == 21) {
          MusicPlayer.playMusic("/Sounds/CrowdApplause.mp3")
          println(s"Congratulations Player ${playerIndex + 1} Wins!")
          players.addWinnings(SharedState.getAmountForPlayer(playerIndex * 3).value)
          playerOutFlags += (playerIndex -> true) // Mark this player as won

          // Disable the hit button so currentPlayer cannot take more cards
          disableHitButton()
          disableStandButton()
          updatePlayerDisplay()

          // To show when currentPlayer obtains 21
        } else if (players.handTotal > 21) {
          MusicPlayer.playMusic("/Sounds/Bust.mp3")
          println(s"Player ${playerIndex + 1} has busted")
          playerOutFlags += (playerIndex -> true) // Mark this player as busted
          disableHitButton()
          showBustImage()
          println(players.money.value)
          updatePlayerDisplay()
        } else {
          MusicPlayer.playMusic("/Sounds/PlayerHits.mp3")
        }
      case _ => println("Player or deck not initialized.")
    }
  }


  // Function to handle when stand button is clicked
  override def handleStandAction(): Unit = {
    val playerIndex = getCurrentPlayerIndex

    // Get the current player based on the index
    val currentPlayer = playerIndex match {
      case 0 => player1
      case 1 => player2
      case 2 => player3
      case _ =>
        println("Invalid player index.")
        return
    }

    standImage.image = new Image(getClass.getResourceAsStream("/Images/NatureStandImage.gif"))
    standImage.visible = true // Make the ImageView visible

    // Hide the ImageView after the GIF plays (2500ms delay for a 2-second GIF)
    delayedUpdate(() => standImage.visible = false, 2500)

    (currentPlayer, dealer, deck) match {

      case (player, Some(dealer), Some(deck)) =>
        MusicPlayer.playMusic("/Sounds/PlayerStands.mp3")
        println(s"Player ${currentPlayerIndex.value + 1} Stands")

        currentPlayer.money.value += 200
        updateMoney()
        natureStand.image = new Image(getClass.getResourceAsStream("/Images/natureStand.gif"))
        natureStand.visible = true // Make the ImageView visible
        // Hide the ImageView after the GIF plays (2000ms delay for a 2-second GIF)
        delayedUpdate(() =>  natureStand.visible = false, 2500)
        // Add Nature specific stand action logic here
        println("Nature stand action handled")

        if (currentPlayer.hasWon) {
          updatePlayerDisplay()
          return
        }

        disableHitButton()
        disableStandButton()

        if (currentPlayerIndex.value < allPlayers.length) {
          // Enable buttons for the next player and update the display
          enableHitButton()
          enableStandButton()
          updatePlayerDisplay()

        } else {
          handleDealerTurn()
          println(f"you have: ${player.money.value} left")
          newGame()
        }
    }
  }

 */



  override def handleDoubleDownAction(): Unit = {
    super.handleDoubleDownAction()
    updateMoney()
    // Add Nature specific double down logic here
    println("Nature double down action handled")
  }

  override def handleRunAction(): Unit = {
    super.handleRunAction()
    updateMoney()
    // Add Nature specific run action logic here
    println("Nature run action handled")
  }

  override def gameStart(): Unit = {
    updateMoney()
    super.gameStart()
    // Add Nature specific game start logic here
    println("Nature game started")
  }

  override def handleExit(): Unit = {
    super.handleExit()
  }

}