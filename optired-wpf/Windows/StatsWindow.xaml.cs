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
    /// Interaction logic for StatsWindow.xaml
    /// </summary>
    public partial class StatsWindow : Window
    {
        public StatsWindow(string totalCalles, string totalPasajeros, string totalRecorridos, string totalViajes, string pasajerosRecorrido )
        {
            
            InitializeComponent();

            lblTotalCalles.Content = totalCalles;
            lblTotalPasajeros.Content = totalPasajeros;
            lblTotalRecorridos.Content = totalRecorridos;
            lblTotalViajes.Content = totalViajes;
            lblPasajerosRecorrido.Content = pasajerosRecorrido;

        }
    }
}
