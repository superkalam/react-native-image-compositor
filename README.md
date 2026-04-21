# react-native-image-compositor

Fast native image compositor for React Native / Expo. Composite images onto custom-sized backgrounds using the Android Canvas API — no WebView, no base64 encoding, no JavaScript overhead.

## Features

- **Native performance** — uses Android Canvas API directly
- **Flexible padding** — absolute pixels or percentage-based, per-side or uniform
- **Scale modes** — `contain`, `cover`, `fill`, `none`
- **9-point alignment** — top/center/bottom × left/center/right
- **Output formats** — JPEG (with quality control) or PNG
- **TypeScript** — fully typed API
- **Android** — iOS support planned

## Installation

```bash
yarn add github:superkalam/react-native-image-compositor
# or
npm install github:superkalam/react-native-image-compositor
```

Then rebuild your native app:

```bash
npx expo prebuild --clean
npx expo run:android
```

## Usage

```typescript
import { compositeImage, ScaleMode, ImageAlignment } from 'react-native-image-compositor';

const result = await compositeImage('file:///path/to/image.jpg', {
  canvasWidth: 800,
  canvasHeight: 600,
  backgroundColor: '#FFFFFF',
  padding: 20,
  scaleMode: ScaleMode.CONTAIN,
  alignment: ImageAlignment.CENTER,
  quality: 0.95,
  format: 'jpeg',
});

console.log(result.uri);   // file URI of the output image
console.log(result.width); // 800
console.log(result.height);// 600
```

### A4 document with percentage padding

```typescript
const result = await compositeImage(imageUri, {
  canvasWidth: 794,
  canvasHeight: 1123,
  backgroundColor: '#FFFFFF',
  padding: 0.08,
  paddingAsPercentage: true,
  scaleMode: ScaleMode.CONTAIN,
});
```

### Per-side padding

```typescript
const result = await compositeImage(imageUri, {
  canvasWidth: 1000,
  canvasHeight: 1000,
  padding: { top: 50, right: 30, bottom: 50, left: 30 },
});
```

## API

### `compositeImage(sourceUri, options)`

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `sourceUri` | `string` | ✅ | `file://` or `content://` URI of the source image |
| `options` | `CompositeOptions` | ✅ | See below |

**Returns:** `Promise<CompositeResult>` — `{ uri, width, height }`

### `CompositeOptions`

| Field | Type | Default | Description |
|-------|------|---------|-------------|
| `canvasWidth` | `number` | required | Output canvas width in pixels |
| `canvasHeight` | `number` | required | Output canvas height in pixels |
| `backgroundColor` | `string` | `'#FFFFFF'` | Hex background color |
| `padding` | `number \| Padding` | `0` | Uniform or per-side padding |
| `paddingAsPercentage` | `boolean` | `false` | Treat padding values as 0.0–1.0 fractions |
| `scaleMode` | `ScaleMode` | `CONTAIN` | How to scale the source image |
| `alignment` | `ImageAlignment` | `CENTER` | Where to place the image on the canvas |
| `quality` | `number` | `0.95` | JPEG quality (0.0–1.0) |
| `format` | `'jpeg' \| 'png'` | `'jpeg'` | Output format |

### `ScaleMode`

| Value | Behaviour |
|-------|-----------|
| `CONTAIN` | Scale to fit, preserve aspect ratio (default) |
| `COVER` | Scale to fill, preserve aspect ratio (may crop) |
| `FILL` | Stretch to fill (may distort) |
| `NONE` | No scaling, original size |

### `ImageAlignment`

`TOP_LEFT` · `TOP_CENTER` · `TOP_RIGHT`  
`CENTER_LEFT` · `CENTER` · `CENTER_RIGHT`  
`BOTTOM_LEFT` · `BOTTOM_CENTER` · `BOTTOM_RIGHT`

## Platform support

| Platform | Status |
|----------|--------|
| Android | ✅ |
| iOS | planned |

## License

MIT
