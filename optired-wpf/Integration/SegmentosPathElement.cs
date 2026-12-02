using System;
using System.Windows.Media;
using System.Collections.Generic;
using System.Text;
using System.Windows;
using OptiRed.Models;


namespace OptiRed.Integration;

public sealed class SegmentosPathElement : FrameworkElement
{
    public static readonly DependencyProperty SegmentosProperty =
        DependencyProperty.Register(
            nameof(Segmentos),
            typeof(IEnumerable<SegmentoModel>),
            typeof(SegmentosPathElement),
            new FrameworkPropertyMetadata(null, FrameworkPropertyMetadataOptions.AffectsRender));

    public static readonly DependencyProperty StrokeProperty =
        DependencyProperty.Register(
            nameof(Stroke),
            typeof(Brush),
            typeof(SegmentosPathElement),
            new FrameworkPropertyMetadata(Brushes.DodgerBlue, FrameworkPropertyMetadataOptions.AffectsRender));

    public static readonly DependencyProperty StrokeThicknessProperty =
        DependencyProperty.Register(
            nameof(StrokeThickness),
            typeof(double),
            typeof(SegmentosPathElement),
            new FrameworkPropertyMetadata(2.5, FrameworkPropertyMetadataOptions.AffectsRender));

    public IEnumerable<SegmentoModel>? Segmentos
    {
        get => (IEnumerable<SegmentoModel>?)GetValue(SegmentosProperty);
        set => SetValue(SegmentosProperty, value);
    }

    public Brush Stroke
    {
        get => (Brush)GetValue(StrokeProperty);
        set => SetValue(StrokeProperty, value);
    }

    public double StrokeThickness
    {
        get => (double)GetValue(StrokeThicknessProperty);
        set => SetValue(StrokeThicknessProperty, value);
    }

    protected override void OnRender(DrawingContext drawingContext)
    {
        base.OnRender(drawingContext);

        if (Segmentos is null)
            return;

        var geometry = new PathGeometry();

        foreach (SegmentoModel segmento in Segmentos)
        {
            var start = new Point(segmento.Inicio.X, segmento.Inicio.Y);
            var control = new Point(segmento.Bezier.X, segmento.Bezier.Y);
            var end = new Point(segmento.Fin.X, segmento.Fin.Y);

            var quadSegment = new QuadraticBezierSegment(control, end, isStroked: true);
            var figure = new PathFigure(start, [quadSegment], closed: false);
            geometry.Figures.Add(figure);
        }

        if (geometry.Figures.Count > 0)
        {
            var pen = new Pen(Stroke, StrokeThickness)
            {
                StartLineCap = PenLineCap.Round,
                EndLineCap = PenLineCap.Round,
                LineJoin = PenLineJoin.Round
            };
            pen.Freeze();

            drawingContext.DrawGeometry(null, pen, geometry);
        }
    }
}