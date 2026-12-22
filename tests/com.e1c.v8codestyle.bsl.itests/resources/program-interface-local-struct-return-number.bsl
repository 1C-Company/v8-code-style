#Region Public

Function Construct()

	Cache = New Structure;
	Cache.Insert("Key", 1);

	Return Cache.Count();

EndFunction

#EndRegion
