using OptiRed.Integration;
using System;
using System.Collections.Generic;
using System.Text;
using System.Windows;
using System.Windows.Controls;
using System.Windows.Data;
using System.Windows.Documents;
using System.Windows.Input;
using System.Windows.Media;
using System.Windows.Media.Imaging;
using System.Windows.Shapes;

namespace OptiRed.Windows
{
    /// <summary>
    /// Interaction logic for MapWindow.xaml
    /// </summary>
    public partial class MapWindow : Window
    {
        public MapWindow(SegmentosPathElement mapaCalles, SegmentosPathElement mapaRecorridos)
        {
            InitializeComponent();

            callesMapa.Segmentos = mapaCalles.Segmentos;
            recorridosMapa.Segmentos = mapaRecorridos.Segmentos;
        }
    }
}
