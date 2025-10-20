package Blackjack.util

import scalafx.scene.media.{Media, MediaPlayer}
import scala.concurrent.{Future, ExecutionContext}
import scala.util.{Failure, Success}
import scala.collection.mutable

object MusicPlayer {
  private val mediaPlayers: mutable.Map[String, MediaPlayer] = mutable.Map.empty
  implicit val ec: ExecutionContext = scala.concurrent.ExecutionContext.global

  def preloadMusic(resourcePath: String)(implicit ec: ExecutionContext): Future[Unit] = {
    Future {
      val resourceUrl = getClass.getResource(resourcePath)
      require(resourceUrl != null, s"Resource not found: $resourcePath")

      val media = new Media(resourceUrl.toString)
      val mediaPlayer = new MediaPlayer(media)
      mediaPlayer.volume = 1.0
      mediaPlayer.setOnReady(() => println(s"MediaPlayer for $resourcePath is ready."))

      mediaPlayers(resourcePath) = mediaPlayer
    }
  }

  def playMusic(resourcePath: String): Unit = {
    mediaPlayers.get(resourcePath).foreach { player =>
      println(s"Playing sound from $resourcePath")
      player.stop()
      player.play()
    }
  }

  def stopPlayback(resourcePath: String): Unit = {
    mediaPlayers.get(resourcePath).foreach { player =>
      player.stop()
    }
  }

  def disposeAll(): Unit = {
    mediaPlayers.values.foreach(_.dispose())
    mediaPlayers.clear()
  }

  def preloadAllMusic()(implicit ec: ExecutionContext): Unit = {
    val sounds = List(
      "/Sounds/ButtonPress.mp3",
      "/Sounds/CardDealing.mp3",
      "/Sounds/PlayerHits.mp3",
      "/Sounds/WinSound.mp3",
      "/Sounds/PlaceYourBets.mp3",
      "/Sounds/Bust.mp3",
      "/Sounds/ButtonPress2.mp3",
      "/Sounds/CrowdApplause.mp3",
      "/Sounds/GoodLuck.mp3",
      "/Sounds/PlayerStands.mp3",
      "/Sounds/PlayerHits.mp3",
      "/Sounds/PlayerDoubles.mp3",
      "/Sounds/PlayerRuns.mp3",

    )

    def preloadSequentially(sounds: List[String]): Unit = {
      sounds match {
        case sound :: remaining =>
          preloadMusic(sound).onComplete {
            case Success(_) => preloadSequentially(remaining)
            case Failure(exception) => println(s"Failed to preload $sound: ${exception.getMessage}")
          }
        case Nil => println("All sounds preloaded successfully.")
      }
    }

    preloadSequentially(sounds)
  }

}

