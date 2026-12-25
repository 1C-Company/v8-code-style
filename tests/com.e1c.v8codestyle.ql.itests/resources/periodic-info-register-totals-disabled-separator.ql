SELECT
    Slice.Code
FROM
    InformationRegister.LastSliceDisabled.SliceLast(, Separator = &Separator) AS Slice;

SELECT
    Slice.Code
FROM
    InformationRegister.FirstSliceDisabled.SliceFirst(, Separator = &Separator) AS Slice;

SELECT
    Slice.Code
FROM
    InformationRegister.LastSliceDisabled.SliceLast(
        , SeparatorIndependently = &SeparatorIndependently
    ) AS Slice;

SELECT
    Slice.Code
FROM
    InformationRegister.FirstSliceDisabled.SliceFirst(
        , SeparatorIndependently = &SeparatorIndependently
    ) AS Slice;

SELECT
    Slice.Code
FROM
    InformationRegister.LastSliceDisabled.SliceLast(
        , (Separator = &Separator AND Code = &Code) OR Code = &AnotherCode
    ) AS Slice;

SELECT
    Slice.Code
FROM
    InformationRegister.FirstSliceDisabled.SliceFirst(
        , Code = &Code AND Separator = &Separator
    ) AS Slice;
