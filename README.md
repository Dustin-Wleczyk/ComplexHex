# ComplexHex for NeoForge 26.3

**Unofficial port for Minecraft 26.3, NeoForge 26.3.0.98 through 26.3.0.102 and Java 25.** All credit for the original project goes to its original owners, authors and credited contributors. [Original project](https://github.com/kineticneticat/ComplexHex) · [Pinned source and original notices](https://github.com/kineticneticat/ComplexHex/tree/d0429bdebf2ede42868d4b64ec610a9127438a6d)

Please do not open pull requests on this fork. Send proposed changes for the original project to its maintainers under their contribution rules. Report problems specific to the NeoForge 26.3 port in this fork’s issue tracker when enabled. See the original material below for its authors, artist, translation, and contributor credits and relative asset links. Recorded attribution: Unverified. Upstream credits kineticcat.

## Build the port

From the root of a local checkout of the `neoforge-26.3` branch, use JDK 25 and the Gradle wrapper in `port/`. Guide conversion also uses Python 3. The first build needs network access for the wrapper, plugins and ordinary Gradle dependencies.

Set `HEXPORT_MAVEN` to a Maven directory containing the exact paths and SHA-256 values in the [build-input lock](port/dependency-lock.json). Use the pinned Hex Casting JAR and POM and any additional files listed for this project. The historical HexPort-produced artifacts are currently available through the local build-input kit. A fresh checkout needs access to those exact files before it can build.

```sh
cd port
./gradlew "-PhexLocalMaven=${HEXPORT_MAVEN:?Set HEXPORT_MAVEN to the extracted maven directory}" :jar
```

In Windows PowerShell, run `cd port` followed by `.\gradlew.bat "-PhexLocalMaven=$env:HEXPORT_MAVEN" :jar`. The gameplay JAR appears in `port/build/libs/` relative to the repository root. Copy that JAR and its required mods into a fresh NeoForge 26.3.0.98 through 26.3.0.102 profile’s `mods/` directory.

### Required runtime dependencies

- Hex Casting `[1.0.0]`
- Kotlin for Forge `[6.4.0,)`
- MoreIotas `[0.1.2+26.3.1,)`

### Optional runtime integrations

Hexal, Hexpose

### Pinned local build and verification inputs

- `at.petrak.hexcasting:hexcasting:1.0.0+26.3.r34.e4eb6b46ee9b` (pinned-base)
- `org.hexcasting.addons.fixture:moreiotas:0.1.2+26.3.1.r34.b22010d34be5` (complexhex-runtime)

## Notices

Both pinned upstream loader descriptors declare MIT and credit kineticcat. The port keeps the MIT terms and the upstream credit. [Port provenance](port/PORT-SOURCE.json)


## Original upstream documentation

# Complex Hex

... is an addon for Hexcasting with whatever I feel like adding lol. \
[wiki](https://complexhex.hexxy.media)

## features
complex numbers - exactly what it says on the tin lmao \
quaternions - " \
Bubbles - put an iota in a bubble (an iota itsself) which when executed via hermes or the likes, will push its contents to the stack \
BIT Manipulation - patterns to summon, kill and manipulate Block, Item, and Text Displays (BITs) 

## Ideas
patterns to allow wisps to wait for an interactionEntity to do something? \
double casting item that would have two different hexes, which would be cast on subsequent uses but preserve ravenmind and/or stack in the middle? \
maybe even a multi-casting item which could have an arbitrary amount of hexes? \
burnt amethyst? made by smelting normal shards which makes it "unhappy" and does the gaslighting thing between brown, yellow, and green shades? \
decorative goblet called a-methustos (where the word amethyst comes from, means not drunk in greek)?

## Build inputs from public sources

To prepare the locked dependencies from public sources, use the [Hex Casting bootstrap](https://github.com/Dustin-Wleczyk/HexMod/blob/neoforge-26.3/port/README.md#build-from-source) with this port and its producer checkouts. Pass its Maven directory to the documented wrapper command.
