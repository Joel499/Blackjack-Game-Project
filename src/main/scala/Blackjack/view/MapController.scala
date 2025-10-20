package Blackjack.view
import Blackjack.MyApp
import Blackjack.MyApp.{player1, player2, player3}
import Blackjack.model.{Dealer, Deck, Player}
import Blackjack.util.SharedState.{currentPlayerIndex, getCurrentPlayerIndex, setCurrentPlayerIndex}
import Blackjack.util.{DetermineWinnerLogic, GameStart, MusicPlayer, SharedState}
import javafx.scene.input.TransferMode
import scalafx.animation.PauseTransition
import scalafx.application.Platform
import scalafx.beans.binding.Bindings
import scalafx.scene.control.{Alert, Button, Label}
import scalafx.scene.image.{Image, ImageView}
import scalafx.scene.input.{ClipboardContent, DragEvent, MouseEvent}
import scalafx.scene.layout.Pane
import scalafx.util.Duration
import scalafx.Includes._
import scalafx.scene.control.Alert.AlertType
import scalafx.scene.{Cursor,SnapshotParameters}
import scalafx.scene.paint.Color
import scala.concurrent.ExecutionContext.Implicits.global
import scala.concurrent.{Future, Promise}
import scala.util.{Failure, Success}



abstract class MapController(val cardImageView: ImageView,
                           val cardImageView1: ImageView,
                           val cardImageView2: ImageView,
                           val cardImageView3: ImageView,
                           val cardImageView4: ImageView,
                           val cardImageView5: ImageView,
                           val cardImageView6: ImageView,
                           val cardImageView7: ImageView,
                           val cardImageView8: ImageView,
                           val cardImageView9: ImageView,
                           val cardImageView10: ImageView,
                           val cardImageView11: ImageView,
                           val cardImageView12: ImageView,
                           val cardImageView13: ImageView,
                           val cardImageView14: ImageView,
                           val player1Icon: ImageView,
                           val player2Icon: ImageView,
                           val player3Icon: ImageView,
                           val dealerCardImageView: ImageView,
                           val dealerCardImageView1: ImageView,
                           val dealerCardImageView2: ImageView,
                           val dealerCardImageView3: ImageView,
                           val dealerCardImageView4: ImageView,
                           val bustImage: ImageView,
                           val coinsRaining: ImageView,
                           val faceDownCard: ImageView,
                           val hitButton: Button,
                           val standButton: Button,
                           val doubleDownButton: Button,
                           val runButton: Button,
                           val betAmount1: Label,
                           val betAmount2: Label,
                           val betAmount3: Label,
                           val moneyLabel2: Label,
                           val chip1: ImageView,
                           val chip2: ImageView,
                           val chip3: ImageView,
                           val chip4: ImageView,
                           val chip5: ImageView,
                           val player2Chip1: ImageView,
                           val player2Chip2: ImageView,
                           val player2Chip3: ImageView,
                           val player2Chip4: ImageView,
                           val player2Chip5: ImageView,
                           val player3Chip1: ImageView,
                           val player3Chip2: ImageView,
                           val player3Chip3: ImageView,
                           val player3Chip4: ImageView,
                           val player3Chip5: ImageView,
                           val chip10: Pane,
                           val chip20: Pane,
                           val chip30: Pane,
                           val chip40: Pane,
                           val chip50: Pane,
                           val dropper: Pane,
                           val standImage: ImageView,
                           val hitImage: ImageView,
                           val doubleImage: ImageView,
                           val runImage: ImageView,
                           val player1Arrow: ImageView,
                           val player2Arrow: ImageView,
                           val player3Arrow: ImageView,

                          ) {

  var deck: Option[Deck] = None
  var dealer: Option[Dealer] = None
  val faceDownCardPath = "/Images/Card Back.png"
  var allPlayers: List[Player] = MyApp.players
  val player1X = -270
  val player1Y = 310
  val player2X = -520
  val player2Y = 275
  val player3X = -4
  val player3Y = 275
  var playerOutFlags: Map[Int, Boolean] = Map(0 -> false, 1 -> false, 2 -> false)
  var playerCurrentIndex: Int = SharedState.getCurrentPlayerIndex


   def currentPlayer: Player = allPlayers(getCurrentPlayerIndex)

  // Method to update icons based on the players' selections
   def updatePlayerIcons(): Unit = {
    setPlayerIcon(player1Icon, allPlayers(0))
    setPlayerIcon(player2Icon, allPlayers(1))
    setPlayerIcon(player3Icon, allPlayers(2))
  }

  // Helper method to set the icon for each player
   def setPlayerIcon(imageView: ImageView, player: Player): Unit = {
    player.getIcon match {
      case Some(icon) => imageView.image = icon.image.value
      case None => imageView.image = new Image("/Images/Playericon1.png") // Fallback to a default image if no icon is set
    }
  }

  // Define a method to handle drag detection for any chip
  def handleDragDetected(event: MouseEvent): Unit = {
    // Identify the chip being dragged by checking its ID
    val (chipValue, chip) = event.getSource match {
      case `chip10` => ("10", chip10)
      case `chip20` => ("20", chip20)
      case `chip30` => ("30", chip30)
      case `chip40` => ("40", chip40)
      case `chip50` => ("50", chip50)
      case _ => ("0", null)
    }

    // If chipValue is non-empty, start the drag-and-drop operation
    if (chipValue.nonEmpty) {

      chip.cursor = Cursor.Hand

      val db = chip.startDragAndDrop(TransferMode.MOVE)
      val content = new ClipboardContent()
      content.putString(chipValue) // Set the value for the dragged chip
      db.setContent(content)

      // Take a snapshot of the chip to use as the drag image
      val params = new SnapshotParameters()
      params.setFill(Color.Transparent) // Ensure background is transparent
      val dragImage = chip.snapshot(params, null)

      // Set the drag view image
      db.setDragView(dragImage, dragImage.getWidth / 2, dragImage.getHeight / 2)

      event.consume()
    }
  }

  // Handle dragging action on the chip
  def handleDragOver(event: DragEvent): Unit = {

    if (event.getGestureSource != dropper && event.getDragboard.hasString) {
      event.acceptTransferModes(TransferMode.MOVE)
    }
    event.consume()
  }

  // Function to handle the dropping of the chip into the Pane
  def handleDragDropped(event: DragEvent): Unit = {
    val db = event.getDragboard
    var success = false
    if (db.hasString) {
      val chipValue = db.getString.toDouble
      val totalBet = currentPlayer.betAmount.value + chipValue.toInt
      currentPlayer.placeBet(chipValue.toInt)
      currentPlayer.betAmount.value = totalBet
      println(s"Shared state updated to ${currentPlayer.betAmount.value}")
      println(s"Current Player Index: ${getCurrentPlayerIndex}")
      updateChips(currentPlayer.betAmount.value, getCurrentPlayerIndex)
      updateLabelColorForPlayer(getCurrentPlayerIndex,totalBet)
      success = true
    }
    event.setDropCompleted(success)
    event.consume()

  }

  // Initialize currentPlayer and deck instances
  def setDeckAndDealer(deck: Deck, dealer: Dealer): Unit = {
    this.dealer = Some(dealer)
    this.deck = Some(deck)

    SharedState.setCurrentPlayerIndex(0)

    moneyLabel2.text <== Bindings.createStringBinding(
      () => f"Your Money: ${currentPlayer.money.value}",
      currentPlayer.money)

  }

  // Helper function for delayed execution with a fixed 500 ms delay
  def delayedUpdate(action: () => Unit, delayDuration: Int): Unit = {
    val promise = Promise[Unit]()
    Future {
      Thread.sleep(delayDuration) // delay accordingly
      promise.success(())
    }
    promise.future.foreach { _ =>
      Platform.runLater(() => action())
    }
  }

  // Display currentPlayer cards when game starts
  def displayPlayerCards(cardImagePath1: String, cardImagePath2: String): Unit = {
    currentPlayer.translateAndFlipPlayerCard(cardImageView1, getClass.getResource(faceDownCardPath).toString, getClass.getResource(cardImagePath2).toString, player1X, player1Y, 30)

    delayedUpdate(() => {
      currentPlayer.translateAndFlipPlayerCard(cardImageView, getClass.getResource(faceDownCardPath).toString, getClass.getResource(cardImagePath1).toString, player1X, player1Y, 0)
    }, 500)
  }

  // Display currentPlayer cards when game starts
   def displayPlayer2Cards(cardImagePath1: String, cardImagePath2: String): Unit = {
    currentPlayer.translateAndFlipPlayerCard(cardImageView5, getClass.getResource(faceDownCardPath).toString, getClass.getResource(cardImagePath2).toString, player2X, player2Y, 30)

    delayedUpdate(() => {
      currentPlayer.translateAndFlipPlayerCard(cardImageView6, getClass.getResource(faceDownCardPath).toString, getClass.getResource(cardImagePath1).toString, player2X, player2Y, 0)
    }, 500)
  }

  // Display currentPlayer cards when game starts
   def displayPlayer3Cards(cardImagePath1: String, cardImagePath2: String): Unit = {
    currentPlayer.translateAndFlipPlayerCard(cardImageView7, getClass.getResource(faceDownCardPath).toString, getClass.getResource(cardImagePath2).toString, player3X, player3Y, 30)
    delayedUpdate(() => {
      currentPlayer.translateAndFlipPlayerCard(cardImageView8, getClass.getResource(faceDownCardPath).toString, getClass.getResource(cardImagePath1).toString, player3X, player3Y, 0)
    }, 500)
  }

   def displayPlayerCard(cardImagePath: String, cardNumber: Int): Unit = {
    val playerIndex = getCurrentPlayerIndex

    // Define coordinates for each player
    val (playerX, playerY) = playerIndex match {
      case 0 => (player1X, player1Y)
      case 1 => (player2X, player2Y)
      case 2 => (player3X, player3Y)
      case _ =>
        println("Invalid player index.")
        return
    }

    // Mapping for card image views for different players
    val imageViewMap = playerIndex match {
      case 0 => Map(
        2 -> cardImageView2,
        3 -> cardImageView3,
        4 -> cardImageView4
      )
      case 1 => Map(
        2 -> cardImageView9,
        3 -> cardImageView10,
        4 -> cardImageView11
      )
      case 2 => Map(
        2 -> cardImageView12,
        3 -> cardImageView13,
        4 -> cardImageView14
      )
      case _ =>
        println("Invalid player index.")
        return
    }

    // Get the image view for the card number
    imageViewMap.get(cardNumber) match {
      case Some(imageView) =>
        val baseOffset = -30
        val positionOffset = (cardNumber - 2) * -30
        val position = baseOffset + positionOffset

        currentPlayer.translateAndFlipPlayerCard(
          imageView,
          getClass.getResource(faceDownCardPath).toString,
          getClass.getResource(cardImagePath).toString,
          playerX,
          playerY,
          position
        )
      case None =>
        println("Only five cards are supported in this view.")
    }
  }

  // Initialize function to display cards for dealer
   def displayDealerCards(cardImagePath: String, faceDownCardPath: String): Unit = {
    dealer.foreach(_.translateAndFlipDealerCard(dealerCardImageView, getClass.getResource(faceDownCardPath).toString, getClass.getResource(cardImagePath).toString, 0))

    delayedUpdate(() => {
      dealer.foreach(_.translateAndFlipDealerCard(dealerCardImageView1, getClass.getResource(faceDownCardPath).toString, getClass.getResource(faceDownCardPath).toString, -40))
    }, 500)

  }

  // Similarly Instances where Dealer cards exceeds the count of 2 are initialized
   def displayDealerCard(cardImagePath: String, cardNumber: Int): Unit = {
    cardNumber match {
      case 2 => delayedUpdate(() => dealer.foreach(_.translateAndFlipDealerCard(dealerCardImageView2, getClass.getResource(faceDownCardPath).toString, getClass.getResource(cardImagePath).toString, -80))
        , 1000)
      case 3 =>
        delayedUpdate(() => {
          dealer.foreach(_.translateAndFlipDealerCard(dealerCardImageView3, getClass.getResource(faceDownCardPath).toString, getClass.getResource(cardImagePath).toString, -120))
        }, 2000)
      case 4 =>
        delayedUpdate(() => {
          dealer.foreach(_.translateAndFlipDealerCard(dealerCardImageView4, getClass.getResource(faceDownCardPath).toString, getClass.getResource(cardImagePath).toString, -160))
        }, 3000)
      case _ => println("Only five cards are supported in this view.")
    }
  }

  def handleHitAction(): Unit = {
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
        hitImage.image = new Image(getClass.getResourceAsStream("/Images/Hit.gif"))
        hitImage.visible = true // Make the ImageView visible
        // Hide the ImageView after the GIF plays (2000ms delay for a 2-second GIF)
        delayedUpdate(() => hitImage.visible = false, 2500)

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

  // Method to handle the dealer's turn
  def handleDealerTurn(): Unit = {

    delayedUpdate(() => MusicPlayer.playMusic("/Sounds/WinSound.mp3"), 500)

    (currentPlayer, dealer, deck) match {
      case (player, Some(dealer), Some(deck)) =>

        moneyLabel2.disable = true

        dealer.rotateCard(dealerCardImageView1, getClass.getResource(faceDownCardPath).toString, getClass.getResource(dealer.hand(1).imageFile).toString)
        // Handle dealer's turn
        dealer.play(deck)

        dealer.hand.drop(2).zipWithIndex.foreach { case (card, index) =>
          displayDealerCard(card.imageFile, index + 2) // +2 because index starts at 0 and first two cards are already shown
        }

        val dealerTotal = dealer.handTotal
        val alert = new Alert(AlertType.Information) {
          title = "Dealer's Turn"
          headerText = s"Dealer's total is: $dealerTotal"
          contentText = ""
        }
        alert.dialogPane().getStylesheets.add(getClass.getResource("/styles.css").toExternalForm)


        if (dealerTotal > 21) {
          alert.headerText = "Dealer Busts!"
          alert.contentText = "Dealer busts! Here are the results:"
          allPlayers.zipWithIndex.foreach { case (player, index) =>
            if (!playerOutFlags.getOrElse(index, false)) {
              alert.contentText.value += s"\nPlayer ${index + 1} wins!"
              player.addWinnings(SharedState.getAmountForPlayer(index).value * 2)
            } else {
              alert.contentText.value += s"\nPlayer ${index + 1} loses!"
            }
          }
          delayedUpdate(() => alert.showAndWait(),3000)
        } else {
          val activePlayers = allPlayers.zipWithIndex
            .filter { case (_, index) => !playerOutFlags.getOrElse(index, false) } // Filter out players who are out

          if (activePlayers.nonEmpty) {
            val dealerHandTotal = dealer.handTotal
            val winAlert = new Alert(AlertType.Information) {
              title = "Game Results"
              headerText = "Final Results:"
              contentText = ""
            }
            winAlert.dialogPane().getStylesheets.add(getClass.getResource("/styles.css").toExternalForm)


            activePlayers.foreach { case (player, index) =>
              val playerHandTotal = player.handTotal
              val result = DetermineWinnerLogic.determineWinner(playerHandTotal, dealerHandTotal)

              result match {
                case 1 =>
                  winAlert.contentText.value += s"\nPlayer ${index + 1} wins!"
                  player.addWinnings(player.betAmount.value * 2)
                case 2 =>
                  winAlert.contentText.value += s"\nPlayer ${index + 1} loses!"
                case 3 =>
                  winAlert.contentText.value += s"\nPlayer ${index + 1} pushes!"
                  player.addWinnings(player.betAmount.value)
              }
            }
            delayedUpdate(() => winAlert.showAndWait(),3000)
          } else {
            val noPlayersAlert = new Alert(AlertType.Information) {
              title = "No Active Players"
              headerText = "No active players to evaluate."
            }
            noPlayersAlert.dialogPane().getStylesheets.add(getClass.getResource("/styles.css").toExternalForm)
            noPlayersAlert.showAndWait()
          }
        }
    }
  }

  def handleStandAction(): Unit = {
    println("Handling stand action")

    standImage.image = new Image(getClass.getResourceAsStream("/Images/Stand.gif"))
    standImage.visible = true

    // Hide the ImageView after the GIF plays (2500ms delay for a 2-second GIF)
    delayedUpdate(() => standImage.visible = false, 2500)

    (currentPlayer, dealer, deck) match {
      case (player, Some(dealer), Some(deck)) =>
        MusicPlayer.playMusic("/Sounds/PlayerStands.mp3")
        println(s"Player ${currentPlayerIndex.value + 1} stands")

        if (currentPlayer.hasWon) {
          println("Player has already won. Updating display.")
          updatePlayerDisplay()
          return
        }

        disableHitButton()
        disableStandButton()

        if (currentPlayerIndex.value < allPlayers.length) {
          println("Moving to next player")
          enableHitButton()
          enableStandButton()
          updatePlayerDisplay()
        } else {
          println("Handling dealer turn")
          handleDealerTurn()
          println(s"Player ${player.name.value} has: ${player.money.value} left")
          newGame()
        }
      case _ =>
        println("Invalid player, dealer, or deck state")
    }
  }

  def handleDoubleDownAction(): Unit = {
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
      // Move to the next player if current player has already won
      updatePlayerDisplay()
      return
    }

    (currentPlayer, deck, dealer) match {
      case (players, Some(deck), Some(dealer)) =>
        MusicPlayer.playMusic("/Sounds/PlayerDoubles.mp3")
        doubleImage.image = new Image(getClass.getResourceAsStream("/Images/Double.gif"))
        doubleImage.visible = true // Make the ImageView visible

        // Hide the ImageView after the GIF plays (2500ms delay for a 2-second GIF)
        delayedUpdate(() => doubleImage.visible = false, 2500)

        if (players.doubleDown(SharedState.getAmountForPlayer(playerIndex).value)) {
          SharedState.getAmountForPlayer(playerIndex).value *= 2
          // Draw a new card for the currentPlayer
          val newCard = deck.dealCard()
          newCard.foreach { card =>
            players.addCard(card) // Use your existing method to add the card to the currentPlayer's hand
            displayPlayerCard(card.imageFile, players.hand.size - 1) // Show the new card
          }

          // Check if the player's hand total is 21 or more
          if (players.handTotal == 21) {
            MusicPlayer.playMusic("/Sounds/CrowdApplause.mp3")
            println(s"Congratulations Player ${playerIndex + 1} Wins!")
            players.addWinnings(SharedState.getAmountForPlayer(playerIndex).value * 3)
            playerOutFlags += (playerIndex -> true) // Mark this player as won

            // Move to the next player
            updatePlayerDisplay()

          } else if (players.handTotal > 21) {
            MusicPlayer.playMusic("/Sounds/Bust.mp3")
            println(s"Player ${playerIndex + 1} has busted")
            playerOutFlags += (playerIndex -> true) // Mark this player as busted
            disableHitButton()
            showBustImage()
            println(players.money.value)

            // Move to the next player
            updatePlayerDisplay()

          } else {
            // If the hand total is less than 21, move to the next player
            updatePlayerDisplay()
          }

        } else {
          println("Insufficient funds for double down.")
        }

      case _ =>
        println("Player, deck, or dealer not initialized.")
    }
  }

  def handleRunAction(): Unit = {
    if (currentPlayer.hand.size == 2 && currentPlayer.handTotal == 15) {
      MusicPlayer.playMusic("/Sounds/PlayerRuns.mp3")
      println(s"Player ${currentPlayerIndex.value + 1} runs!")
      runImage.image = new Image(getClass.getResourceAsStream("/Images/Run.gif"))
      runImage.visible = true // Make the ImageView visible

      // Hide the ImageView after the GIF plays (2500ms delay for a 2-second GIF)
      delayedUpdate(() => runImage.visible = false, 2500)

      currentPlayer.addWinnings(SharedState.amount.value)
      updatePlayerDisplay()
    } else if (currentPlayer.hand.size > 2) {
      // Hand size is more than 2

      println("You can't run, you already have more than 2 cards!")
    } else if (currentPlayer.handTotal != 15) {
      // Hand total is not 15
      println(currentPlayer.handTotal)
      println("You can't run, your hand total is not 15!")
    }
  }

  def updateChips(betAmount: Double, currentPlayerIndex: Int): Unit = {
    val playerChips = currentPlayerIndex match {
      case 0 => List(chip1, chip2, chip3, chip4, chip5)
      case 1 => List(player2Chip1, player2Chip2, player2Chip3, player2Chip4, player2Chip5)
      case 2 => List(player3Chip1, player3Chip2, player3Chip3, player3Chip4, player3Chip5)
      // Add more cases if you have more players

    }

    // Hide all chips initially
    playerChips.foreach(_.setVisible(false))

    // Show the appropriate chips based on bet amount
    for (i <- playerChips.indices) {
      if (betAmount >= (i + 1) * 100) {
        playerChips(i).setVisible(true)
      }
    }
  }

  // Method to show image when currentPlayer busts
   def showBustImage(): Unit = {
    bustImage.image = new Image(getClass.getResourceAsStream("/Images/Bust.gif"))
    bustImage.visible = true // Make the ImageView visible

    // Hide the ImageView after the GIF plays (2000ms delay for a 2-second GIF)
    delayedUpdate(() => bustImage.visible = false, 2500)

  }

  // Method to disable hit button
   def disableHitButton(): Unit = {
    hitButton.disable = true
  }

  // Method to disable stand button
   def disableStandButton(): Unit = {
    standButton.disable = true
  }

  def resetGame(): Unit = {
    // Clear currentPlayer and dealer hands
    allPlayers.foreach(_.clearHand()) // Assuming a clearHand method in Player
    dealer.foreach(_.clearHand()) // Assuming a clearHand method in Dealer

    // Clear card images
    clearCardImages()

    // Reset bet amount display
    SharedState.resetAllAmounts() // Reset bet amount to 0 or the initial value

    // Re-enable buttons
    enableHitButton()
    enableStandButton()
    setCurrentPlayerIndex(0)
    playerCurrentIndex = 0
  }

   def clearCardImages(): Unit = {
    // Create a sequence of all card image views
    val cardImageViews = Seq(
      cardImageView, cardImageView1, cardImageView2, cardImageView3, cardImageView4,
      cardImageView5, cardImageView6, cardImageView7, cardImageView8, cardImageView9,
      cardImageView10, cardImageView11, cardImageView12, cardImageView13, cardImageView14,
      dealerCardImageView, dealerCardImageView1, dealerCardImageView2, dealerCardImageView3,
      dealerCardImageView4
    )

    // Reset translate and rotation properties
    cardImageViews.foreach { imageView =>
      imageView.translateX = 0
      imageView.translateY = 0
      imageView.rotate = 0
    }

    // Clear images
    cardImageViews.foreach(_.image = null)

    // Set initial layout positions
    val initialCardX: Double = 878 // X-coordinate of the initial position
    val initialCardY: Double = 230 // Y-coordinate of the initial position

    cardImageViews.foreach { imageView =>
      imageView.layoutX = initialCardX
      imageView.layoutY = initialCardY
    }
  }

   def enableHitButton(): Unit = {
    hitButton.disable = false
  }

   def enableStandButton(): Unit = {
    standButton.disable = false
  }

  def gameStart(): Unit = {
    MusicPlayer.playMusic("/Sounds/CardDealing.mp3")


    (deck, allPlayers, dealer) match {
      case (Some(d), p, Some(dealer)) =>

        d.shuffle()

        moneyLabel2.disable = false
        updatePlayerIcons()

        // Deal cards to Player 1
        val player1Cards = List(d.dealCard(), d.dealCard()).flatten
        player1Cards.foreach(p(0).addCard)

        // Deal cards to Player 2
        val player2Cards = List(d.dealCard(), d.dealCard()).flatten
        player2Cards.foreach(p(1).addCard)

        // Deal cards to Player 3
        val player3Cards = List(d.dealCard(), d.dealCard()).flatten
        player3Cards.foreach(p(2).addCard)

        // Display cards for each player with delay
        delayedUpdate(() => displayPlayerCards(p(0).hand(0).imageFile, p(0).hand(1).imageFile), 1000)
        delayedUpdate(() => displayPlayer2Cards(p(1).hand(0).imageFile, p(1).hand(1).imageFile), 2000)
        displayPlayer3Cards(p(2).hand(0).imageFile, p(2).hand(1).imageFile)

        // Deal cards to the dealer
        val dealerCards = List(d.dealCard(), d.dealCard()).flatten
        dealerCards.foreach(dealer.addCard)

        if (dealerCards.size == 2) {
          delayedUpdate(() => displayDealerCards(dealer.hand(0).imageFile, faceDownCardPath), 3000)
        } else {
          println("Unable to deal two dealer cards at this time")
        }

        // Check for initial 21 for each player
        p.foreach { player =>
          if (player.handTotal == 21) {
            MusicPlayer.playMusic("/Sounds/CrowdApplause.mp3")
            println(s"Congratulations Player ${p.indexOf(player) + 1} hits 21 and wins immediately!")
            player.addWinnings(SharedState.getAmountForPlayer(p.indexOf(player)).value * 2)
            player.hasWon = true // Set the flag to indicate this player has already won
            playerOutFlags += (p.indexOf(player) -> true)
          }
        }

        // Update label colors based on the initial bet amounts
        p.zipWithIndex.foreach { case (player, index) =>
          val betAmount = player.betAmount.value
          updateLabelColorForPlayer(index, betAmount)
        }

        MusicPlayer.playMusic("/Sounds/GoodLuck.mp3")

      case _ =>
        println("Deck, allPlayers, or dealer not initialized.")
    }

    startGameInterface()
  }

  def startGameInterface(): Unit = {

    // Updating the chips and UI elements
    updateChips(player1.betAmount.value,0)
    updateChips(player2.betAmount.value,1)
    updateChips(player3.betAmount.value,2)


    moneyLabel2.text <== Bindings.createStringBinding(
      () => f"${allPlayers(playerCurrentIndex).name.value}'s Money: ${allPlayers(playerCurrentIndex).money.value}",
      allPlayers(playerCurrentIndex).money)

    betAmount1.text <== Bindings.createStringBinding(
      () => s"${player1.name.value} Bet: $$${player1.betAmount.value}",
      player1.betAmount
    )

    betAmount2.text <== Bindings.createStringBinding(
      () => f"${player2.name.value} Bet: $$${player2.betAmount.value}",
      player2.betAmount
    )

    betAmount3.text <== Bindings.createStringBinding(
      () => f"${player3.name.value} Bet: $$${SharedState.getAmountForPlayer(2).value}",
      player3.betAmount
    )

    betAmount1.styleClass.add("betAmount")
    delayedUpdate(() => player1Arrow.visible = true, 4500)

  }

   def updateLabelColorForPlayer(playerIndex: Int, amount: Int): Unit = {
    val label = playerIndex match {
      case 0 => betAmount1 // Label for Player 1
      case 1 => betAmount2 // Label for Player 2
      case 2 => betAmount3 // Label for Player 3
      // Add more cases if you have more players
      case _ => return
    }
    val color = amount match {
      case x if x < 200 => Color.Maroon // Custom yellow
      case x if x >= 200 && x < 400 => Color.web("#c89b3c")
      case x if x >= 400 => Color.web("#9ACD32")
    }
    label.textFill = color
  }

  def updatePlayerDisplay(): Unit = {

    if (currentPlayerIndex.value < 2) {
      currentPlayerIndex.value += 1
      println(getCurrentPlayerIndex)
      moneyLabel2.text <== Bindings.createStringBinding(
        () => f"${allPlayers(playerCurrentIndex).name.value}'s Money: ${allPlayers(playerCurrentIndex).money.value}",
        allPlayers(playerCurrentIndex).money)

      // Clear previous CSS classes
      betAmount1.styleClass.remove("betAmount")
      betAmount2.styleClass.remove("betAmount")
      player1Arrow.visible = false
      player2Arrow.visible = false

      // Apply CSS class based on the current player index
      getCurrentPlayerIndex match {
        case 1 =>
          betAmount2.styleClass.add("betAmount")
          player2Arrow.visible = true
        case 2 =>
          betAmount3.styleClass.add("betAmount")
          player3Arrow.visible = true

        case _ =>
          // Handle unexpected cases
          println(s"Unexpected player index: ${currentPlayerIndex.value}")
      }


    } else {
      delayedUpdate(() => handleDealerTurn(), 1000)
      delayedUpdate(() => newGame(), 1000)
      betAmount3.styleClass.remove("betAmount")
      player3Arrow.visible = false

    }

    enableStandButton()
    enableHitButton()
  }

  def newGame(): Unit = {
    val delayDuration = 5000
    val delayBeforeBettingScreen = 1000

    allPlayers.foreach(player => player.handsPlayed.value += 1)

    val pause = new PauseTransition(Duration(delayDuration))
    pause.setOnFinished { _ =>
      println("Resetting game and starting a new one...")
      resetGame()

      val bettingScreenPause = new PauseTransition(Duration(delayBeforeBettingScreen))
      bettingScreenPause.setOnFinished { _ =>
        MyApp.showBettingScreen()
      }
      bettingScreenPause.play()

    }
    pause.play()
  }

  def initialize(): Unit = {
    GameStart.setOnStartGame(() => gameStart())

  }

  def handleExit(): Unit = {
    // Load all players from the database

    println(s"Loaded ${allPlayers.size} players from the database.")

    // Save each player
    allPlayers.foreach { player =>
      val saveResult = player.savePlayer(player)
      saveResult match {
        case Success(_) =>
          println(s"Player ${player.name.value} saved successfully!")
        case Failure(e) =>
          println(s"Error saving player ${player.name.value}: ${e.getMessage}")
      }
    }

    val stage = hitButton.getScene.getWindow.asInstanceOf[javafx.stage.Stage]
    stage.close()
  }
}
