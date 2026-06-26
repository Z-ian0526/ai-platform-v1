<script>
export default {
  name: 'MenuItem',
  functional: true,
  props: {
    icon: {
      type: String,
      default: ''
    },
    title: {
      type: String,
      default: ''
    }
  },
  render(h, context) {
    const { icon, title } = context.props
    const vnodes = []

    if (icon) {
      vnodes.push(<svg-icon icon-class={icon}/>)
    }

    if (title) {
      if (title.length > 5) {
        vnodes.push(<span slot='title' class='menu-item-title' title={(title)}>{(title)}</span>)
      } else {
        vnodes.push(<span slot='title' class='menu-item-title'>{(title)}</span>)
      }
    }
    return vnodes
  }
}
</script>
