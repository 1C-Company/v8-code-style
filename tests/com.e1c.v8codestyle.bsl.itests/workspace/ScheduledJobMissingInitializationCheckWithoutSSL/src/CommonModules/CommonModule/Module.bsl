Procedure SecondPosCall() Export

	A = 1;
	CommonUse.OnStartScheduledJobExecution();

EndProcedure

Procedure FirstPosCall() Export

	CommonUse.OnStartScheduledJobExecution();

EndProcedure

Procedure NoInitCall() Export // ERROR

EndProcedure

Procedure NoScheduleReference() Export

EndProcedure

Procedure CallInsideIf() Export

	If True Then
		CommonUse.OnStartScheduledJobExecution();
	EndIf;

EndProcedure

Procedure FirstPosCallPL() Export

	CommonCEL.OnStartScheduledJobExecution();

EndProcedure