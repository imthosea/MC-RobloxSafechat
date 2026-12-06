## Preset files

Unlike the config, there's no GUI for this, so you'll need to modify files to customize this.

You can find all your presets in `<minecraft dir>/config/robloxsafechat/presets`. By default there's five: Roblox, Modern Roblox, Hypixel, Rec Room, and SSBU. These defaults will be regenerated if the presets folder is deleted.

Each XML file in the folder is a preset you can select in the config menu.

<p>
  <img height="300" src="../doc_assets/docs/2.png">
</p>

## Making new presets

So you want to make your own preset? It's quite simple, really.

Make sure the root tag of the XML is `<mcsafechat></mcsafechat>`.

A chat is defined like this:
```xml
<Chat text="this is a chat"/>
```
and a group is defined like this:
```xml
<Group name="this is a group">
  <!--put stuff inside this-->
</Group>
```

What if we put some together? (You can also download the XML <a href="../doc_assets/docs/GroupsDemo.xml?raw=true" target="_blank">here.</a>)
```xml
<mcsafechat>
  <Chat text="This is in the root group."/>
  <Group name="Here's a group!">
    <Chat text="This is in the above group!"/>
    <Group name="This group is inside the above group!">
      <Chat text="This is inside a group inside the root group!"/>
    </Group>
  </Group>
  <Group name="Group and Soup">
    <Chat text="Do you like soup?"/>
  </Group>
</mcsafechat>
```
<p>
  <img height="500" src="../doc_assets/docs/3.png" />
</p>

Simple enough right?
And now that you know how to make presets, you can customize it however you want, medium, rare, or well done.
