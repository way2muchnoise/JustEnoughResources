# JustEnoughResources [![Downloads](http://cf.way2muchnoise.eu/short_240630_downloads.svg)](https://minecraft.curseforge.com/projects/240630) [![Build Status](https://app.travis-ci.com/way2muchnoise/JustEnoughResources.svg?branch=master)](https://app.travis-ci.com/github/way2muchnoise/JustEnoughResources)

A rewrite of [NotEnoughResources](https://github.com/hilburn/NotEnoughResources) using [JustEnoughItems](https://github.com/mezz/JustEnoughItems)

If you want to generate custom ore graphs, I advise [RegionScanner](https://github.com/RundownRhino/RegionScanner).

For custom dimensions, an entry in `world-gen.json` can specify `min_y` (the Y coordinate of the first distribution value) and `height` (the number of levels). Both are optional and default to -64 and 384. The level numbers in `distrib` remain zero-based offsets from `min_y`. For example, `min_y: -128` and `height: 256` cover Y=-128 through Y=127.
