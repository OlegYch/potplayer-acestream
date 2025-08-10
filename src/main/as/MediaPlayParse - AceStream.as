// #replaced by build
string Name = "AceStream";

// #replaced by build
bool debug = false;

/*
	AceStream media parse (torrent-tv)
*/
string GetTitle()
{
	return Name;
}

string GetVersion()
{
	return "1";
}

string GetDesc()
{
	return "https://acestream.org";
}

string GetStatus()
{
	return GetTitle();
}

bool PlayitemCheck(const string &in path)
{
	if (path.findFirst("acestream:") >= 0) return true;
	if (path.findFirst(":6878") >= 0) return true;
	return false;
}

string PlayitemParse(const string &in path, dictionary &MetaData, array<dictionary> &QualityList)
{
  if (debug)
  {
    HostOpenConsole();
  }
	string AcePath = "%APPDATA%\\AceStream\\engine\\ace_engine.exe";
	string AceCommand = "-Command Start-Process -WindowStyle Hidden -FilePath \"cmd\" -ArgumentList \"/c\", \"" + AcePath + "\"";
	string res = HostExecuteProgram("powershell", AceCommand);
  HostPrintUTF8(AceCommand + ": " + res);
	string url;
	if (path.findFirst("acestream://") >= 0)
	{
	  array<string> parts = path.split("acestream://");
		url = "http://127.0.0.1:6878/ace/getstream?id=" + parts[parts.length() - 1];
	}
	else
	{
		url = path;
	}
  HostIncTimeOut(5000);
	HostPrintUTF8("url: " + url);
	return url;
}

