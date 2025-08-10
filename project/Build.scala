import sbt.*
import sbt.Keys

object Build {
  lazy val build        = taskKey[Seq[File]]("build")
  lazy val deploy       = taskKey[Unit]("deploy")
  lazy val deployTarget = settingKey[File]("potplayer dir")

  case class Config(Name: String)

  def settings = Seq(
    deployTarget                                  := file("""d:\program files\PotPlayer\"""),
    Compile / Keys.compile / Keys.skip            := true,
    Compile / Keys.packageBin / Keys.artifactName := ((_, _, _) => "potplayer-acestream.zip"),
    Compile / Keys.productDirectories             := Seq(file("target/potplayer-acestream")),
    Compile / Keys.products := {
      build.value ++
        (Compile / Keys.productDirectories).value
    },
    Compile / Keys.unmanagedSourceDirectories            := Seq((Compile / Keys.sourceDirectory).value / "as"),
    Compile / Keys.unmanagedSources / Keys.includeFilter := ("*.as"),
    Compile / Keys.packageTimestamp                      := None,
    build := {
      val debug      = deployTarget.value.exists()
      val target     = (Compile / Keys.productDirectories).value.head
      val source     = IO.read((Compile / Keys.sources).value.head)
      val sourceIcon = (Compile / Keys.resourceDirectory).value / "acestream.ico"
      val configs = List(
        Config("AceStream"),
      )
      val files = configs.flatMap { config =>
        val compiled = source
          .replaceFirst("string Name =.*", "string Name = \"" + config.Name + "\";")
          .replaceFirst("bool debug =.*", "bool debug = " + debug + ";")
        val compiledAs = target / s"MediaPlayParse - ${config.Name}.as"
        IO.write(compiledAs, compiled)
        val compiledIcon = target / s"MediaPlayParse - ${config.Name}.ico"
        IO.copyFile(sourceIcon, compiledIcon)
        Seq(compiledAs, compiledIcon)
      }
      files
    },
    deploy := {
      val built = build.value
      IO.copy(built.map(f => (f, deployTarget.value / "Extension/Media/PlayParse" / f.name)), CopyOptions().withOverwrite(true))
      import scala.sys.process.*
      (deployTarget.value / "KillPot64.exe").absolutePath.!
      Seq((deployTarget.value / "PotPlayerMini64.exe").absolutePath, "acestream://efc60cfe5e3a349baa02bcc49f6647c21a9c3c5b").run()
    },
  )
}
