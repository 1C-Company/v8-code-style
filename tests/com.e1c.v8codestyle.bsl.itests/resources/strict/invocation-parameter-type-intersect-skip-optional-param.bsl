// @strict-types

// Parameters:
//  Param1 - String
//  Param2 - Number
//  Param3 - Boolean
//  Param4 - Number
Procedure TestProcedure(Param1, Param2, Param3 = False, Param4 = Undefined)
	
EndProcedure

Procedure CallerProcedure()
	
	Param1 = "123";
	Param2 = 456;
	Param3 = True;
	Param4 = 789;
	
	TestProcedure(Param1, Param2);
	TestProcedure(Param1, Param2, Param3);
	TestProcedure(Param1, Param2, , Param4);
	TestProcedure(Param1, Param2, Param3, Param4);
	
EndProcedure
