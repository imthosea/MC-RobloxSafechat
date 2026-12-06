## Config file
The config file is located in the safechat folder under `<minecraft dir>/config/robloxsafechat/config.json`.
Usually, you shouldn't need to modify this file because there is an in-game settings GUI:
<p>
  <img height="300" src="../doc_assets/docs/1.png" />
</p>

But, if you do modify the file, you can set decimal values to outside the range that's allowed in game, like having a scale smaller than 0.4 or bigger than 1.2.
Do note that doing so may cause problems, though.

The default config will regenerate if the file is deleted. And that config is as follows:
```json
{
  "config_version": 3,
  "selected_preset": "Roblox",
  "scale": 0.8,
  "instantly_send": true,
  "close_after_send": true,
  "text_scale_threshold": 0.7,
  "groups_are_also_texts": false,
  "show_arrows_next_to_groups": true,
  "flip_groups": true
}
```

Need some help? You can hover over most these options in the menu for an explanation.
