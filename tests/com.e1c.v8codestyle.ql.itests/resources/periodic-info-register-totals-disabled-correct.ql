SELECT
    Slice.Code
FROM
    InformationRegister.LastSliceEnabled.SliceLast(, Code = &Code) AS Slice;

SELECT
    Slice.Code
FROM
    InformationRegister.LastSliceDisabled.SliceLast(&Period) AS Slice;

SELECT
    Slice.Code
FROM
    InformationRegister.FirstSliceDisabled.SliceFirst(&Period) AS Slice;

SELECT
    Slice.Code
FROM
    InformationRegister.LastSliceDisabled.SliceLast() AS Slice;

SELECT
    Slice.Code
FROM
    InformationRegister.FirstSliceDisabled.SliceFirst() AS Slice;

SELECT
    Slice.Code
FROM
    InformationRegister.LastSliceDisabled.SliceLast(, Description = &Description) AS Slice;

SELECT
    Slice.Code
FROM
    InformationRegister.LastSliceDisabled.SliceLast(, Amount = &Amount) AS Slice;

SELECT
    Slice.Code
FROM
    InformationRegister.FirstSliceDisabled.SliceFirst(, Amount = &Amount) AS Slice;

SELECT
    Slice.Code
FROM 
	InformationRegister.LastSliceDisabled.SliceLast(, Code = &Code AND Description = &Description) AS Slice;

SELECT
    Slice.Code
FROM 
	InformationRegister.LastSliceDisabled.SliceLast(, Code = &Code AND Amount = &Amount) AS Slice;

SELECT
    Slice.Code
FROM 
	InformationRegister.LastSliceDisabled.SliceLast(, Code IN (SELECT T.Code FROM InformationRegister.LastSliceDisabled AS T)) AS Slice;

SELECT
    Slice.Code
FROM 
	InformationRegister.LastSliceDisabled.SliceLast(, Code IN (SELECT Code FROM InformationRegister.LastSliceDisabled)) AS Slice;
	
SELECT
    Slice.Code
FROM
    InformationRegister.LastSliceDisabled.SliceLast({(&Period)}, Code = &Code) AS Slice;
	

SELECT
    Slice.Code
FROM 
	InformationRegister.LastSliceDisabled.SliceLast(, Currency.Rate = &Rate) AS Slice;