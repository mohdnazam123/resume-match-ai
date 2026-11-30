# Bugs Log

## Bug 1: Integer division se match % galat aaya

**Reproduce:** SkillMatcher.matchPercentage mein `* 100.0` ki jagah `* 100`
likha. JD mein 3 skills, resume se 1 match.

**Find:** Output 33.0 aaya, expected 33.33. Har step ka type dekha:
countMatched() int deta hai, int * 100 bhi int, int / int bhi int,
isliye decimal kat gaya.

**Fix:** `* 100.0` kiya taaki calculation double mein ho.

**Seekh:** Percentage ya ratio nikalte waqt kam se kam ek operand double
rakho. Aur test mein aise numbers lo jinka division poora na ho.