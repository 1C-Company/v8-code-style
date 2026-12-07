SELECT * FROM InformationRegister.LastSliceDisabled.SliceLast(DATETIME(2026, 12, 1), Code = &Code)
;

SELECT * FROM InformationRegister.LastSliceDisabled.SliceLast(, Code = &Code AND Description = &Description)
;

SELECT * FROM InformationRegister.LastSliceDisabled.SliceLast(, Code IN (SELECT T.Code AS Code FROM InformationRegister.LastSliceDisabled AS T))
;

SELECT * FROM InformationRegister.LastSliceDisabled.SliceLast(, Currency.Rate = &Rate)
;