> [!IMPORTANT]
> **This is an unofficial Minecraft 26.3 (Fabric / Create Fly) port, made with AI.**
> The porting work (code changes and test runs) was done by **Claude**, an AI model by
> Anthropic, directed by the owner of this repository. Treat the code as AI-written: it has not had a
> line-by-line human review.
>
> It is not made or endorsed by the original author. Please report problems with this port here, not to them.
>
> - **Started from:** [osyrisrblx/Create-Vertical-Chain-Conveyors](https://github.com/osyrisrblx/Create-Vertical-Chain-Conveyors) 1.3.1 (NeoForge 1.21.1)
> - **Changes:** moved to Fabric 26.3 and Create Fly 6.0.9-3 (see below)
> - **Art:** no textures in this port.
> - **License:** MIT, as before (see `LICENSE` and `THIRD_PARTY_NOTICES.md`)
> - **Modified:** December 2026

# Create: Vertical Chain Conveyors (unofficial port)

Lets Create's Chain Conveyors mount on floors, ceilings and walls. It adds no new block or item:
place the normal Chain Conveyor against any face, then connect conveyors with chains as usual.

## Requires

- Minecraft 26.3, Fabric Loader 0.20.1 or newer, Fabric API
- Create Fly 26.3, 6.0.9-3 or newer 6.0.x
- On both the server and the client

## Configuration

`config/verticalchainconveyors.properties`, read at startup. The server's value applies to everyone on it.

```properties
allowSteepMixedAxisConnections=false
```

Links between conveyors on the same axis (floor to floor, floor to ceiling, wall to the same wall) keep
Create's 45-degree slope limit. Links between conveyors on different axes, such as a wall conveyor chained
down to a floor conveyor, may leave each wheel up to 67.5 degrees out of its plane. Set the option to
`true` to allow steeper links between different axes.

## Differences from the original

- Create Encased chain conveyor variants are not handled (the code for them was specific to NeoForge).
- The setting is a properties file, not a NeoForge server config.
- No mod icon: the original logo includes artwork its MIT license does not cover.

## Testing

`gradlew build` runs the original's math tests. In game, checked once on a test server and client:
connecting floor, wall and ceiling conveyors with a chain, shaft power passing through the chains,
a package crossing from a floor conveyor to a wall conveyor, and how the parts are drawn.

Not tried: riding a chain, the selection outline, frogports on a wall or ceiling conveyor, breaking
conveyors and chains, survival chain costs, restarting the server, rotating or mirroring with
schematics, and rendering with Flywheel switched off.
