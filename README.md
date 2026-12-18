# Vintage Editor – Grayscale Image Editor in Java

Individual project for the **Introduction to Programming** course of the BSc in Computer Engineering at ISCTE – University Institute of Lisbon (2025/2026).

A grayscale image editor where each image is a matrix of integers from 0 (black) to 255 (white). It is built on the [Greyditor](https://github.com/andre-santos-pt/greyditor) framework.

## Features

**Filters:** lighten, darken, contrast, grain, invert

**Effects:** mirror horizontally, mirror vertically, margin, vignette, grid, lines

**Operations:** darken area, square, expand, crop, posterize, rotate 90°, blur, "Old" (grain + vignette + margin), "Retro" (blur + contrast + vignette)

**Editing:** copy, cut and paste of a selected area, plus **multi-level undo**. The undo uses a custom stack built as a linked list, where each node keeps a full copy of the image before an operation.

The editor can also load and save images.

## Technologies

Java · 2D arrays · linked-list stack · Greyditor

## How to run

1. Set up the Greyditor framework by following its [README](https://github.com/andre-santos-pt/greyditor/blob/main/README.md).
2. Add `VintageEditor.java` to the project.
3. Run it and open an image. You can pass an image path as an argument, or choose one from the window.
