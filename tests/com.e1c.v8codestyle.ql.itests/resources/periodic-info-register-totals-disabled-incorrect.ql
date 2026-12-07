SELECT
    Slice.Code
FROM
    InformationRegister.LastSliceDisabled.SliceLast(, Code = &Code) AS Slice;

SELECT
    Slice.Code
FROM
    InformationRegister.LastSliceDisabled.SliceLast(
        , Code = &Code OR Code = &AnotherCode
    ) AS Slice;

SELECT
    Slice.Code
FROM
    InformationRegister.LastSliceDisabled.SliceLast(
        , (Code = &Code) OR Code = &AnotherCode
    ) AS Slice;

SELECT
    Slice.Code
FROM
    InformationRegister.FirstSliceDisabled.SliceFirst(, Code = &Code) AS Slice;

SELECT
    Slice.Code
FROM
    InformationRegister.FirstSliceDisabled.SliceFirst(
        , Code = &Code AND Code = &Code
    ) AS Slice;
