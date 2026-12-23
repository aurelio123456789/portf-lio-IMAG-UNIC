# Redes e Virtualização

## Hipervisores
| Tipo | Onde corre | Exemplos |
|---|---|---|
| Tipo 1 | Diretamente no hardware | VMware ESXi, Proxmox VE |
| Tipo 2 | Sobre um sistema operativo | VirtualBox, VMware Workstation |

## Diagnóstico de rede

| Objetivo | Windows | Debian |
|---|---|---|
| Ver endereços IP | `ipconfig /all` | `ip a` |
| Testar ligação | `ping 8.8.8.8` | `ping -c 4 8.8.8.8` |
| Ver a rota | `tracert google.com` | `traceroute google.com` |
| Testar DNS | `nslookup google.com` | `getent hosts google.com` |

## Modos de rede no VirtualBox
- **NAT:** a máquina virtual acede à Internet através do computador anfitrião.
- **Bridge:** a máquina virtual aparece como mais um equipamento na rede.
- **Host-only:** comunicação apenas com o anfitrião e outras máquinas virtuais.
