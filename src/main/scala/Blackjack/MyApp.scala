package Blackjack
import Blackjack.model.{Card, Dealer, Deck, Player}
import Blackjack.util.MusicPlayer.{ec, preloadAllMusic}
import Blackjack.util.{Database, MusicPlayer, SharedState}
import Blackjack.view.{BettingScreenController, GameScreenController, LeaderboardController, MapController, MapScreenController, NatureMapController, NewPlayerScreenController, RulesScreenController, SpookyMapController}
import javafx.{scene => jfxs}
import scalafx.Includes._
import scalafx.application.JFXApp
import scalafx.application.JFXApp.PrimaryStage
import scalafx.beans.value.ObservableValue
import scalafx.collections.ObservableBuffer
import scalafx.scene.Scene
import scalafx.scene.image.{Image, ImageView}
import scalafx.stage.{Modality, Stage}
import scalafxml.core.{FXMLLoader, NoDependencyResolver}

import javax.sound.midi.ControllerEventListener
import scala.util.{Failure, Success}

object MyApp extends JFXApp {
  Database.setupDB()

  MusicPlayer.preloadAllMusic()




  // transform path of RootLayout.fxml to URI for resource location.
  private val rootResource = getClass.getResource("/Blackjack/view/MainMenu.fxml")
  // initialize the loader object.
  val loader = new FXMLLoader(rootResource, NoDependencyResolver)
  var selectedMap: String = ""


  // Load root layout from fxml file.
  loader.load();
  // retrieve the root component BorderPane from the FXML
  private val roots = loader.getRoot[jfxs.layout.AnchorPane]
  // initialize stage
  stage = new PrimaryStage {
    title = "Blackjack Game"
    scene = new Scene {
      icons += new Image(getClass.getResourceAsStream("/images/icon.png"))
      stylesheets += getClass.getResource("/styles.css").toExternalForm
      root = roots
    }
  }


  // Initialize a new deck and shuffle it
  val deck = new Deck
  deck.shuffle()

  val player1 = new Player
  val player2 = new Player
  val player3 = new Player
  val dealer = new Dealer
  val players: List[Player] = List(player1,player2,player3)



  def showGameScreen(): Any = {
    val resource = getClass.getResource("/Blackjack/view/GameScreen.fxml")
    val loader = new FXMLLoader(resource, NoDependencyResolver)
    loader.load()
    val control = loader.getController[GameScreenController#Controller]
    // Initialize Player and deck within controller
    control.setDeckAndDealer(deck,dealer)
    val roots2 = loader.getRoot[jfxs.layout.AnchorPane]

    val dialog = new Stage() {
      initModality(Modality.ApplicationModal)
      initOwner(stage)
      scene = new Scene {
        icons += new Image(getClass.getResourceAsStream("/images/icon.png"))
        stylesheets += getClass.getResource("/styles.css").toString
        root = roots2
      }
    }

    dialog.show()
    control.initialize()
  }

  def showRules(): Unit = {
    val resource = getClass.getResource("/Blackjack/view/Rules.fxml")
    val loader = new FXMLLoader(resource, NoDependencyResolver)
    loader.load();
    val control = loader.getController[RulesScreenController#Controller]

    val roots3 = loader.getRoot[jfxs.layout.AnchorPane]
    // Add the loaded AnchorPane to the existing pane
    val dialog = new Stage() {
      initModality(Modality.ApplicationModal)
      initOwner(stage)
      scene = new Scene {
        icons += new Image(getClass.getResourceAsStream("/images/icon.png"))
        stylesheets += getClass.getResource("/styles.css").toString
        root = roots3
      }
    }
    control.dialogStage = Some(dialog)
    dialog.showAndWait()
  }

  def showBettingScreen(): Unit = {
    val resource = getClass.getResource("/Blackjack/view/BettingScreen.fxml")
    val loader = new FXMLLoader(resource, NoDependencyResolver)
    loader.load();

    val control = loader.getController[BettingScreenController#Controller]
    control.setPlayer()
    control.applyMapStyle(selectedMap)

    val roots4 = loader.getRoot[jfxs.layout.AnchorPane]
    // Add the loaded AnchorPane to the existing pane
    val dialog = new Stage() {
      initModality(Modality.ApplicationModal)
      initOwner(stage)
      scene = new Scene {
        icons += new Image(getClass.getResourceAsStream("/images/icon.png"))
        stylesheets += getClass.getResource("/styles.css").toString
        root = roots4
      }
    }
    control.dialogStage = Some(dialog)

    dialog.show()
  }

  def showNewPlayerScreen(): Unit = {
    val resource = getClass.getResource("/Blackjack/view/NewPlayerScreen.fxml")
    val loader = new FXMLLoader(resource, NoDependencyResolver)
    loader.load();
    val control = loader.getController[NewPlayerScreenController#Controller]
    control.applyMapStyle(selectedMap)

    val roots5 = loader.getRoot[jfxs.layout.AnchorPane]
    // Add the loaded AnchorPane to the existing pane
    val dialog = new Stage() {
      initModality(Modality.ApplicationModal)
      initOwner(stage)
      scene = new Scene {
        icons += new Image(getClass.getResourceAsStream("/images/icon.png"))
        stylesheets += getClass.getResource("/styles.css").toString
        root = roots5
      }
    }
    control.dialogStage = Some(dialog)
    dialog.showAndWait()
  }

  def showLeaderboardScreen(): Any = {
    val resource = getClass.getResource("/Blackjack/view/Leaderboard.fxml")
    val loader = new FXMLLoader(resource, NoDependencyResolver)
    loader.load();

    val control = loader.getController[LeaderboardController#Controller]

    val roots6 = loader.getRoot[jfxs.layout.AnchorPane]
    // Add the loaded AnchorPane to the existing pane
    val dialog = new Stage() {
      initModality(Modality.ApplicationModal)
      initOwner(stage)
      scene = new Scene {
        icons += new Image(getClass.getResourceAsStream("/images/icon.png"))
        stylesheets += getClass.getResource("/styles.css").toString
        root = roots6
      }
    }
    control.dialogStage = Some(dialog)

    dialog.show()
    control.initialize()
  }

  def showSpookyScreen(): Any = {
    val resource = getClass.getResource("/Blackjack/view/SpookyMap.fxml")
    val loader = new FXMLLoader(resource, NoDependencyResolver)
    loader.load()
    val control = loader.getController[SpookyMapController#Controller]
    // Initialize Player and deck within controller
    control.setDeckAndDealer(deck,dealer)
    val roots7 = loader.getRoot[jfxs.layout.AnchorPane]

    val dialog = new Stage() {
      initModality(Modality.ApplicationModal)
      initOwner(stage)
      scene = new Scene {
        icons += new Image(getClass.getResourceAsStream("/images/icon.png"))
        stylesheets += getClass.getResource("/styles.css").toString
        root = roots7
      }
    }

    dialog.show()
    control.initialize()
  }

  def showNatureScreen(): Any = {
    val resource = getClass.getResource("/Blackjack/view/NatureMap.fxml")
    val loader = new FXMLLoader(resource, NoDependencyResolver)
    loader.load()
    val control = loader.getController[NatureMapController#Controller]
    // Initialize Player and deck within controller
    control.setDeckAndDealer(deck,dealer)
    val roots8 = loader.getRoot[jfxs.layout.AnchorPane]

    val dialog = new Stage() {
      initModality(Modality.ApplicationModal)
      initOwner(stage)
      scene = new Scene {
        icons += new Image(getClass.getResourceAsStream("/images/icon.png"))
        stylesheets += getClass.getResource("/styles.css").toString
        root = roots8
      }
    }

    dialog.show()
    control.initialize()
  }

  def showMapSelectorScreen(): Unit = {
    val resource = getClass.getResource("/Blackjack/view/MapSelector.fxml")
    val loader = new FXMLLoader(resource, NoDependencyResolver)
    loader.load();
    val control = loader.getController[MapScreenController#Controller]

    val roots9 = loader.getRoot[jfxs.layout.AnchorPane]
    // Add the loaded AnchorPane to the existing pane
    val dialog = new Stage() {
      initModality(Modality.ApplicationModal)
      initOwner(stage)
      scene = new Scene {
        icons += new Image(getClass.getResourceAsStream("/images/icon.png"))
        stylesheets += getClass.getResource("/styles.css").toString
        root = roots9
      }
    }
    control.dialogStage = Some(dialog)
    dialog.showAndWait()
  }







}





